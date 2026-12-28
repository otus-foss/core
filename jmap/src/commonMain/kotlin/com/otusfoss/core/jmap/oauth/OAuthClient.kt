package com.otusfoss.core.jmap.oauth

import com.otusfoss.core.jmap.JmapClient
import com.otusfoss.core.jmap.JmapException
import io.ktor.http.Parameters
import io.ktor.http.ParametersBuilder
import io.ktor.http.parameters
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.putJsonArray
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

/**
 * OAuth 2.0 for a public client: discovery, registration, and tokens. It has no client secret.
 * Every endpoint must be https, no redirect is followed with a token, and nothing is sent twice.
 */
public class OAuthClient(
    client: JmapClient,
    private val clock: Clock = Clock.System,
) {
    private val http = OAuthHttp(client)
    private val discovery = OAuthDiscovery(client, http)

    /**
     * The authorization server of the JMAP server at [sessionUrl], or null when it offers no sign-in
     * this client can use. Sends no credentials. Throws a [JmapException] when nothing answers, and
     * when the server redirects to another origin, which is not contacted.
     */
    public suspend fun discover(sessionUrl: String): OAuthServer? = discovery.server(sessionUrl)

    /** Registers this app at [server] (RFC 7591) and returns the client id it gives. */
    public suspend fun register(
        server: OAuthServer,
        appName: String,
        redirectUri: String,
        scopes: Set<String>,
    ): String {
        val endpoint = server.registrationEndpoint ?: throw JmapException.OAuthRefused(null)
        val answer = http.postJson(endpoint, registration(appName, redirectUri, scopes))
        return answer.text("client_id") ?: throw JmapException.OAuthRefused(null)
    }

    /** Trades the [code] of a finished sign-in for its tokens, proving it with the PKCE [verifier]. */
    public suspend fun exchange(
        server: OAuthServer,
        clientId: String,
        redirectUri: String,
        code: String,
        verifier: String,
    ): OAuthGrant {
        val form =
            parameters {
                append("grant_type", "authorization_code")
                append("client_id", clientId)
                append("redirect_uri", redirectUri)
                append("code", code)
                append("code_verifier", verifier)
                appendResource(server.resource)
            }
        val empty =
            OAuthGrant("", null, null, clientId, server.tokenEndpoint, server.revocationEndpoint, server.resource)
        return empty.renewedWith(http.postForm(server.tokenEndpoint, form))
    }

    /** New tokens for [grant]. The old refresh token may stop working once this returns. */
    internal suspend fun refresh(grant: OAuthGrant): OAuthGrant {
        val refreshToken = grant.refreshToken ?: throw JmapException.Unauthorized()
        val form =
            parameters {
                append("grant_type", "refresh_token")
                append("client_id", grant.clientId)
                append("refresh_token", refreshToken)
                appendResource(grant.resource)
            }
        return grant.renewedWith(http.postForm(grant.tokenEndpoint, form))
    }

    /**
     * Ends [grant] at its server (RFC 7009), when the server has an endpoint for it. The refresh token
     * goes first, because revoking it also ends the access tokens it gave.
     */
    public suspend fun revoke(grant: OAuthGrant) {
        val endpoint = grant.revocationEndpoint ?: return
        http.postForm(endpoint, grant.revocation())
    }

    /** This grant with the tokens of [answer]. A server that keeps the refresh token leaves it out. */
    private fun OAuthGrant.renewedWith(answer: JsonObject): OAuthGrant {
        val token = answer.text("access_token")
        val isBearer = answer.text("token_type").equals("bearer", ignoreCase = true)
        if (token == null || !isBearer) throw JmapException.OAuthRefused(null)
        val lifetime = (answer["expires_in"] as? JsonPrimitive)?.longOrNull
        return OAuthGrant(
            accessToken = token,
            refreshToken = answer.text("refresh_token") ?: refreshToken,
            expiresAtMillis = lifetime?.let { (clock.now() + it.seconds).toEpochMilliseconds() },
            clientId = clientId,
            tokenEndpoint = tokenEndpoint,
            revocationEndpoint = revocationEndpoint,
            resource = resource,
        )
    }
}

private fun OAuthGrant.revocation(): Parameters =
    parameters {
        append("client_id", clientId)
        append("token", refreshToken ?: accessToken)
        append("token_type_hint", if (refreshToken == null) "access_token" else "refresh_token")
    }

private fun ParametersBuilder.appendResource(resource: String?) {
    if (resource != null) append("resource", resource)
}

private fun registration(
    appName: String,
    redirectUri: String,
    scopes: Set<String>,
): JsonObject =
    buildJsonObject {
        put("client_name", JsonPrimitive(appName))
        put("token_endpoint_auth_method", JsonPrimitive("none"))
        put("scope", JsonPrimitive(scopes.joinToString(" ")))
        putJsonArray("redirect_uris") { add(JsonPrimitive(redirectUri)) }
        putJsonArray("grant_types") { GRANT_TYPES.forEach { add(JsonPrimitive(it)) } }
        putJsonArray("response_types") { add(JsonPrimitive("code")) }
    }

private val GRANT_TYPES = listOf("authorization_code", "refresh_token")

/** [OAuthClient.revoke] for a caller that goes on either way. Returns whether the server agreed. */
public suspend fun OAuthClient.revokeQuietly(grant: OAuthGrant): Boolean =
    try {
        revoke(grant)
        true
    } catch (expected: JmapException) {
        false
    }
