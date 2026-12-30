package com.otusfoss.core.jmap.oauth

import kotlinx.serialization.Serializable

/**
 * An authorization server a public client can use with a code and PKCE. Its endpoints come from
 * [OAuthClient.discover] or from an app's own declaration of a provider.
 */
@Serializable
public data class OAuthServer(
    val issuer: String,
    val authorizationEndpoint: String,
    val tokenEndpoint: String,
    /** Where a client registers itself (RFC 7591); null when the client id is agreed another way. */
    val registrationEndpoint: String? = null,
    /** Where a token is revoked (RFC 7009); null when the server has no such endpoint. */
    val revocationEndpoint: String? = null,
    /** Whether every redirect names the issuer (RFC 9207), so one without it must be refused. */
    val sendsIssuer: Boolean = false,
    /** The resource the tokens are for (RFC 8707), when the server names it. */
    val resource: String? = null,
    val scopes: Set<String> = emptySet(),
)
