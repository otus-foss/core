package com.otusfoss.core.jmap.oauth

import com.otusfoss.core.jmap.JmapClient
import com.otusfoss.core.jmap.JmapException
import com.otusfoss.core.jmap.origin
import io.ktor.http.URLBuilder
import io.ktor.http.Url
import io.ktor.http.encodedPath
import io.ktor.http.takeFrom
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

/** Finds a JMAP server's authorization server from its metadata (RFC 9728, then RFC 8414). */
internal class OAuthDiscovery(
    private val client: JmapClient,
    private val http: OAuthHttp,
) {
    suspend fun server(sessionUrl: String): OAuthServer? {
        val session = client.getFollowingRedirects(client.urls.parse(sessionUrl)) { null }.first
        val resource = http.getJson(session.wellKnown("oauth-protected-resource"))?.takeIf { it.covers(session) }
        val issuer = resource?.texts("authorization_servers")?.firstOrNull() ?: session.issuer()
        val metadata = http.getJson(client.urls.parse(issuer).wellKnown("oauth-authorization-server"))
        return metadata
            ?.takeIf { it.text("issuer") == issuer && it.allowsPublicClients() }
            ?.toServer(issuer, resource)
    }

    /** Null when an endpoint is missing or is not https. */
    private fun JsonObject.toServer(
        issuer: String,
        resource: JsonObject?,
    ): OAuthServer? =
        try {
            OAuthServer(
                issuer = issuer,
                authorizationEndpoint = endpoint("authorization_endpoint") ?: return null,
                tokenEndpoint = endpoint("token_endpoint") ?: return null,
                registrationEndpoint = endpoint("registration_endpoint") ?: return null,
                revocationEndpoint = endpoint("revocation_endpoint"),
                sendsIssuer = flag("authorization_response_iss_parameter_supported"),
                resource = resource?.text("resource"),
                scopes = (resource?.texts("scopes_supported") ?: texts("scopes_supported").orEmpty()).toSet(),
            )
        } catch (expected: JmapException.InsecureUrl) {
            null
        }

    private fun JsonObject.endpoint(name: String): String? = text(name)?.also { client.urls.parse(it) }

    /** Whether this metadata speaks for [session]: the same origin, and a path at or above it. */
    private fun JsonObject.covers(session: Url): Boolean {
        val resource = text("resource")?.let { client.urls.parseOrNull(it) } ?: return false
        val path = resource.encodedPath.trimEnd('/')
        val isAbove = session.encodedPath == path || session.encodedPath.startsWith("$path/")
        return resource.origin() == session.origin() && isAbove
    }
}

/** Whether a client without a secret may sign in with a code and an `S256` proof. */
private fun JsonObject.allowsPublicClients(): Boolean =
    "code" in texts("response_types_supported").orEmpty() &&
        "S256" in texts("code_challenge_methods_supported").orEmpty() &&
        "none" in texts("token_endpoint_auth_methods_supported").orEmpty()

private fun JsonObject.flag(name: String): Boolean = (get(name) as? JsonPrimitive)?.booleanOrNull == true

private fun JsonObject.texts(name: String): List<String>? =
    (get(name) as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }

/** The metadata address both RFCs build: the well-known [name] goes between the host and the path. */
private fun Url.wellKnown(name: String): String {
    val path = encodedPath.trimEnd('/')
    return URLBuilder()
        .takeFrom(issuer())
        .apply { encodedPath = "/.well-known/$name$path" }
        .buildString()
}

/** The issuer a server without resource metadata has: its own origin, without the default port. */
private fun Url.issuer(): String {
    val shownPort = if (port == protocol.defaultPort) "" else ":$port"
    return "${protocol.name}://$host$shownPort"
}
