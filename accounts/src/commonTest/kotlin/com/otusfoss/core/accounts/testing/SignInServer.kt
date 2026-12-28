package com.otusfoss.core.accounts.testing

import com.otusfoss.core.accounts.domain.BrowserReturn
import com.otusfoss.core.accounts.domain.SignInBrowser
import com.otusfoss.core.jmap.JmapClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.forms.FormDataContent
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.http.Url
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.io.IOException

const val SIGN_IN_SESSION_URL = "https://mail.example.org/jmap/session"

/**
 * A JMAP server that is its own authorization server, in memory. It answers for every host, so it
 * stands in for a declared provider too. It gives tokens only for [code] and the verifier's proof.
 */
class SignInServer {
    val code = "code-secret"
    var session = STALWART_SESSION
    var offersSignIn = true
    var isOffline = false
    var registrationError: String? = null
    var tokenError: String? = null
    var acceptsItsTokens = true
    var acceptsPasswords = false
    var refreshToken = "refresh-secret"
    var onApi: suspend () -> Unit = {}
    var onRefresh: suspend () -> Unit = {}
    var onRegister: suspend () -> Unit = {}
    val requests = mutableListOf<Url>()
    val exchanges = mutableListOf<Parameters>()
    val revoked = mutableListOf<String?>()
    val client = JmapClient(MockEngine { answer(it) })

    private suspend fun MockRequestHandleScope.answer(request: HttpRequestData): HttpResponseData {
        requests += request.url
        if (isOffline) throw IOException("offline")
        val form = (request.body as? FormDataContent)?.formData
        return when (request.url.encodedPath) {
            "/.well-known/oauth-authorization-server" -> {
                if (offersSignIn) {
                    json(
                        metadata(request.url.host),
                    )
                } else {
                    missing()
                }
            }

            "/auth/register" -> {
                onRegister()
                registrationError?.let { refuse(it) } ?: json("""{"client_id":"registered"}""")
            }

            "/auth/token", "/oauth/refresh" -> {
                token(requireNotNull(form))
            }

            "/auth/revoke", "/oauth/revoke" -> {
                json("").also { revoked += form?.get("token") }
            }

            "/jmap/session" -> {
                authorized(request, session)
            }

            "/jmap/" -> {
                onApi().let { authorized(request, mailboxes((request.body as TextContent).text)) }
            }

            else -> {
                missing()
            }
        }
    }

    private suspend fun MockRequestHandleScope.token(form: Parameters): HttpResponseData {
        exchanges += form
        val isRefresh = form["grant_type"] == "refresh_token"
        if (isRefresh) onRefresh()
        return when {
            tokenError != null -> refuse(tokenError.orEmpty())
            isRefresh -> json(tokens("renewed-secret"))
            form["code"] != code -> refuse("invalid_grant")
            else -> json(tokens(refreshToken))
        }
    }

    private fun MockRequestHandleScope.authorized(
        request: HttpRequestData,
        text: String,
    ): HttpResponseData {
        val sent = request.headers[HttpHeaders.Authorization]
        val isToken = acceptsItsTokens && sent == "Bearer access-secret"
        val isAllowed = sent == null || isToken || (acceptsPasswords && sent.startsWith("Basic "))
        return if (isAllowed) json(text) else respond("", HttpStatusCode.Unauthorized)
    }

    private fun MockRequestHandleScope.json(text: String) =
        respond(text, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))

    private fun MockRequestHandleScope.refuse(error: String) =
        respond("""{"error":"$error"}""", HttpStatusCode.BadRequest)

    private fun MockRequestHandleScope.missing() = respond("", HttpStatusCode.NotFound)

    private companion object {
        fun tokens(refresh: String) =
            """{"access_token":"access-secret","token_type":"bearer","expires_in":3600,"refresh_token":"$refresh"}"""

        fun mailboxes(request: String): String {
            val id = Regex("\"Mailbox/get\",\\{.*},\"([^\"]+)\"").find(request)?.groupValues?.get(1)
            return """
                {"methodResponses":[["Mailbox/get",{"accountId":"d333333","state":"m","list":[],"notFound":[]},"$id"]],
                 "sessionState":"s1"}
                """.trimIndent()
        }

        fun metadata(host: String) =
            """
            {"issuer":"https://$host","authorization_endpoint":"https://$host/login",
             "token_endpoint":"https://$host/auth/token","registration_endpoint":"https://$host/auth/register",
             "revocation_endpoint":"https://$host/auth/revoke","response_types_supported":["code"],
             "code_challenge_methods_supported":["S256"],"token_endpoint_auth_methods_supported":["none"],
             "scopes_supported":["openid","offline_access","urn:ietf:params:oauth:scope:mail"],
             "authorization_response_iss_parameter_supported":true}
            """.trimIndent()
    }
}

/** A browser that keeps the pages it was asked to show. */
class FakeBrowser(
    var works: Boolean = true,
) : SignInBrowser {
    private val channel = Channel<BrowserReturn>(Channel.UNLIMITED)
    val pages = mutableListOf<Url>()
    override val returns = channel.receiveAsFlow()

    override fun open(url: String): Boolean {
        if (works) pages += Url(url)
        return works
    }

    fun returnWith(result: BrowserReturn) {
        channel.trySend(result)
    }

    /** The redirect a provider sends for the last page, with [answer] such as `code=x`. */
    fun redirect(
        answer: String,
        state: String? = pages.last().parameters["state"],
        issuer: String? = "https://mail.example.org",
    ): String = pages.last().parameters["redirect_uri"] + "?$answer&state=$state" + issuer?.let { "&iss=$it" }.orEmpty()
}
