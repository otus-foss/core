package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.SignInProvider
import com.otusfoss.core.jmap.oauth.OAuthServer

/** A provider whose endpoints and client id a build knows, so nothing is looked up or registered. */
public class ProviderDeclaration internal constructor(
    internal val provider: SignInProvider,
    internal val server: OAuthServer,
    internal val clientId: String,
    /** The provider's other origins that receive the tokens, such as the one that serves attachments. */
    internal val trustedOrigins: Set<String>,
)

/**
 * Fastmail for the client [clientId], or null when the build has none. Fastmail takes the address of
 * a client metadata document as the client id; see https://www.fastmail.com/dev/.
 */
public fun fastmail(clientId: String): ProviderDeclaration? =
    clientId.ifBlank { null }?.let {
        ProviderDeclaration(
            SignInProvider("fastmail", "Fastmail", "https://api.fastmail.com/jmap/session"),
            FASTMAIL,
            it,
            trustedOrigins = setOf("https://www.fastmailusercontent.com:443"),
        )
    }

internal val FASTMAIL =
    OAuthServer(
        issuer = "https://api.fastmail.com",
        authorizationEndpoint = "https://api.fastmail.com/oauth/authorize",
        tokenEndpoint = "https://api.fastmail.com/oauth/refresh",
        revocationEndpoint = "https://api.fastmail.com/oauth/revoke",
        sendsIssuer = true,
        scopes =
            setOf(
                "urn:ietf:params:jmap:core",
                "urn:ietf:params:jmap:mail",
                "urn:ietf:params:jmap:submission",
                "urn:ietf:params:jmap:contacts",
                "urn:ietf:params:jmap:vacationresponse",
            ),
    )
