package com.otusfoss.core.jmap.oauth

import com.otusfoss.core.jmap.JmapClient
import com.otusfoss.core.jmap.json
import com.otusfoss.core.jmap.redirect
import com.otusfoss.core.jmap.session
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.forms.FormDataContent
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.http.content.TextContent
import kotlinx.coroutines.yield

const val SESSION_URL = "https://mail.example.org/jmap/session"
const val TOKEN_URL = "https://mail.example.org/auth/token"

/**
 * A JMAP server that is its own authorization server, in memory. It rotates the refresh token on
 * every renewal and refuses one it has already replaced, as a strict server does.
 */
class FakeOAuthServer {
    var accessToken = "access-0"
    var refreshToken = "refresh-0"
    var refusal: String? = null
    var isDown = false
    var downPage = "<html>"
    var rotates = true
    var beforeAnswer: suspend () -> Unit = { yield() }
    var resource = """{"resource":"$SESSION_URL","authorization_servers":["https://mail.example.org"]}"""
    var metadata = metadata()
    val forms = mutableListOf<Pair<String, Parameters>>()
    val paths = mutableListOf<String>()
    var registration = ""
    private var renewals = 0

    val refreshes get() = forms.count { it.second["grant_type"] == "refresh_token" }
    val revoked get() = forms.filter { it.first == "/auth/revoke" }.map { it.second["token"] }

    private val engine = MockEngine { answer(it) }
    val client = JmapClient(engine)

    fun grant(expiresAtMillis: Long? = null) =
        OAuthGrant(
            accessToken,
            refreshToken,
            expiresAtMillis,
            "otus",
            TOKEN_URL,
            "https://mail.example.org/auth/revoke",
            SESSION_URL,
        )

    private suspend fun MockRequestHandleScope.answer(request: HttpRequestData): HttpResponseData {
        val path = request.url.encodedPath
        paths += path
        (request.body as? FormDataContent)?.let { forms += path to it.formData }
        return when (path) {
            "/.well-known/jmap" -> redirect("/jmap/session")
            "/jmap/session" -> authorized(request, session())
            "/jmap/" -> authorized(request, """{"methodResponses":[],"sessionState":"s1"}""")
            "/.well-known/oauth-protected-resource/jmap/session" -> jsonOrMissing(resource)
            "/.well-known/oauth-authorization-server" -> jsonOrMissing(metadata)
            "/auth/register" -> json("""{"client_id":"otus"}""").also { registration = request.text() }
            "/auth/token" -> token(forms.last().second)
            "/auth/revoke" -> respond("", if (isDown) HttpStatusCode.ServiceUnavailable else HttpStatusCode.OK)
            else -> respond("", HttpStatusCode.NotFound)
        }
    }

    private fun MockRequestHandleScope.jsonOrMissing(text: String) =
        if (text.isEmpty()) respond("", HttpStatusCode.NotFound) else json(text)

    private fun MockRequestHandleScope.authorized(
        request: HttpRequestData,
        text: String,
    ): HttpResponseData {
        val sent = request.headers[HttpHeaders.Authorization]
        val isAllowed = sent == "Bearer $accessToken" || (sent == null && request.url.encodedPath == "/jmap/session")
        return if (isAllowed) json(text) else respond("", HttpStatusCode.Unauthorized)
    }

    private suspend fun MockRequestHandleScope.token(form: Parameters): HttpResponseData {
        beforeAnswer()
        val isRenewal = form["grant_type"] == "refresh_token"
        val error = refusal ?: "invalid_grant".takeIf { isRenewal && form["refresh_token"] != refreshToken }
        return when {
            isDown -> respond(downPage, HttpStatusCode.ServiceUnavailable)
            error != null -> respond("""{"error":"$error"}""", HttpStatusCode.BadRequest)
            else -> json(renewedTokens())
        }
    }

    private fun renewedTokens(): String {
        renewals += 1
        accessToken = "access-$renewals"
        if (!rotates) return """{"access_token":"$accessToken","token_type":"bearer","expires_in":3600}"""
        refreshToken = "refresh-$renewals"
        return """
            {"access_token":"$accessToken","token_type":"Bearer","expires_in":3600,"refresh_token":"$refreshToken"}
            """.trimIndent()
    }

    private fun HttpRequestData.text() = (body as TextContent).text

    companion object {
        fun metadata(
            issuer: String = "https://mail.example.org",
            tokenEndpoint: String = TOKEN_URL,
            challenge: String = "S256",
            clientAuth: String = "none",
        ) = """
            {"issuer":"$issuer","authorization_endpoint":"https://mail.example.org/login",
             "token_endpoint":"$tokenEndpoint","registration_endpoint":"https://mail.example.org/auth/register",
             "revocation_endpoint":"https://mail.example.org/auth/revoke","response_types_supported":["code"],
             "code_challenge_methods_supported":["$challenge"],
             "token_endpoint_auth_methods_supported":["$clientAuth"],
             "scopes_supported":["urn:ietf:params:oauth:scope:mail"],
             "authorization_response_iss_parameter_supported":true}
            """.trimIndent()
    }
}
