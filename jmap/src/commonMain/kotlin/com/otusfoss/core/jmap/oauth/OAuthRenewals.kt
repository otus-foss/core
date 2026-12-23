package com.otusfoss.core.jmap.oauth

import com.otusfoss.core.jmap.JmapAuth
import com.otusfoss.core.jmap.JmapException
import com.otusfoss.core.jmap.login.LoginSecret
import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.login.LoginStoreException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.time.Clock

/**
 * The only place that renews a login's tokens. Each login renews once at a time, and a renewed grant
 * is saved before anyone gets it, so a process that ends in between still holds the last saved one.
 *
 * A renewal that fails for now is [JmapException.Unreachable], since nothing was sent and a later
 * try may work. Only a grant that ended for good is [JmapException.Unauthorized].
 */
internal class OAuthRenewals(
    private val oauth: OAuthClient,
    private val logins: LoginStore,
    private val io: CoroutineContext,
    private val clock: Clock,
) {
    private val guard = Mutex()
    private val locks = mutableMapOf<String, Mutex>()

    /** Refresh tokens the server refused for good, by login. Asking again could not help. */
    private val refused = mutableMapOf<String, String>()

    /** The grant of [loginId], renewed when it is ending or when the server [rejected] its credentials. */
    suspend fun current(
        loginId: String,
        rejected: JmapAuth?,
    ): OAuthGrant =
        lockOf(loginId).withLock {
            val secret = savedSecret(loginId)
            val saved = OAuthGrant.decode(secret) ?: throw JmapException.CredentialsUnavailable(loginId)
            val isRejected = rejected != null && rejected.header() == saved.auth().header()
            when {
                !isRejected && !saved.isEnding(clock.now()) -> saved
                !isRejected && saved.refreshToken == null -> saved
                else -> withContext(NonCancellable) { renew(loginId, secret, saved) }
            }
        }

    private suspend fun lockOf(loginId: String): Mutex = guard.withLock { locks.getOrPut(loginId) { Mutex() } }

    private suspend fun savedSecret(loginId: String): String {
        val secret = withContext(io) { logins.secret(loginId) }
        return (secret as? LoginSecret.Found)?.value ?: throw JmapException.CredentialsUnavailable(loginId)
    }

    private suspend fun renew(
        loginId: String,
        secret: String,
        saved: OAuthGrant,
    ): OAuthGrant {
        val refreshToken =
            saved.refreshToken?.takeUnless { it == guard.withLock { refused[loginId] } }
                ?: throw JmapException.Unauthorized()
        val renewed =
            try {
                oauth.refresh(saved)
            } catch (error: JmapException.OAuthRefused) {
                throw failure(loginId, refreshToken, error)
            }
        return keep(loginId, secret, renewed)
    }

    /** What the refusal [error] means for the login. A final one is remembered. */
    private suspend fun failure(
        loginId: String,
        refreshToken: String,
        error: JmapException.OAuthRefused,
    ): JmapException {
        if (!error.endsTheGrant) return JmapException.Unreachable(error)
        guard.withLock { refused[loginId] = refreshToken }
        return JmapException.Unauthorized()
    }

    /**
     * Saves [renewed] in place of [secret]. When the login was removed or signed in again meanwhile,
     * nothing would ever use or end the new tokens, so they are revoked instead.
     */
    private suspend fun keep(
        loginId: String,
        secret: String,
        renewed: OAuthGrant,
    ): OAuthGrant {
        val isSaved =
            try {
                withContext(io) { logins.replaceSecret(loginId, secret, renewed.encoded()) }
            } catch (error: LoginStoreException) {
                throw JmapException.Unreachable(error)
            }
        if (isSaved) return renewed
        oauth.revokeQuietly(renewed)
        return OAuthGrant.decode(savedSecret(loginId)) ?: throw JmapException.CredentialsUnavailable(loginId)
    }
}

/** Whether the refresh token or the client is no longer valid, so only a new sign-in can help. */
private val JmapException.OAuthRefused.endsTheGrant: Boolean
    get() = !isTemporary && error in setOf("invalid_grant", "invalid_client", "unauthorized_client")
