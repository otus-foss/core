package com.otusfoss.core.jmap.oauth

import com.otusfoss.core.jmap.JmapAuth
import com.otusfoss.core.jmap.JmapJson
import com.otusfoss.core.jmap.login.JmapLogin
import com.otusfoss.core.jmap.login.LoginSecret
import com.otusfoss.core.jmap.login.LoginStore
import kotlinx.serialization.Serializable
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * What a sign-in with a provider gives: the tokens, and where to renew and revoke them. It is saved
 * as one secret, so its parts can never disagree. The tokens are never readable or printed.
 */
@Serializable
public class OAuthGrant internal constructor(
    internal val accessToken: String,
    internal val refreshToken: String?,
    private val expiresAtMillis: Long?,
    internal val clientId: String,
    internal val tokenEndpoint: String,
    internal val revocationEndpoint: String?,
    internal val resource: String?,
    /** The server refused the refresh token for good, so it is not sent again. */
    internal val isRefused: Boolean = false,
) {
    internal fun refused(): OAuthGrant =
        OAuthGrant(
            accessToken,
            refreshToken,
            expiresAtMillis,
            clientId,
            tokenEndpoint,
            revocationEndpoint,
            resource,
            isRefused = true,
        )

    public fun auth(): JmapAuth = JmapAuth.Bearer(accessToken)

    /** Whether revoking one of the two would end the other, since both rest on one token of one client. */
    public fun sharesTokenWith(other: OAuthGrant): Boolean =
        revocationEndpoint == other.revocationEndpoint &&
            clientId == other.clientId &&
            (refreshToken ?: accessToken) == (other.refreshToken ?: other.accessToken)

    /** Whether the access token has ended at [now], or will before a request can finish. */
    internal fun isEnding(now: Instant): Boolean =
        expiresAtMillis != null && Instant.fromEpochMilliseconds(expiresAtMillis) - RENEWAL_LEAD <= now

    internal fun encoded(): String = JmapJson.encodeToString(serializer(), this)

    override fun toString(): String = "OAuthGrant(***)"

    internal companion object {
        private val RENEWAL_LEAD = 60.seconds

        /** The saved grant, or null when [secret] is not one. */
        fun decode(secret: String): OAuthGrant? =
            try {
                JmapJson.decodeFromString(serializer(), secret)
            } catch (expected: IllegalArgumentException) {
                // The cause would quote the secret, so it goes no further.
                null
            }
    }
}

/** Saves or replaces [login] with the tokens of [grant]. Throws what [LoginStore.save] throws. */
public fun LoginStore.save(
    login: JmapLogin,
    grant: OAuthGrant,
): Unit = save(login, grant.encoded())

/** The grant saved for the login [id], or null when it has none that can be read. */
public fun LoginStore.grant(id: String): OAuthGrant? =
    (secret(id) as? LoginSecret.Found)?.value?.let(OAuthGrant::decode)
