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

    /** Runs [change] while the tokens of [loginId] are not being renewed. */
    suspend fun <T> between(
        loginId: String,
        change: suspend () -> T,
    ): T = lockOf(loginId).withLock { change() }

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
        if (saved.refreshToken == null || saved.isRefused) throw JmapException.Unauthorized()
        return keep(loginId, secret, refreshed(loginId, secret, saved))
    }

    private suspend fun refreshed(
        loginId: String,
        secret: String,
        saved: OAuthGrant,
    ): OAuthGrant =
        try {
            oauth.refresh(saved)
        } catch (error: JmapException.OAuthRefused) {
            throw failure(loginId, secret, saved, error)
        } catch (error: JmapException.ResponseTooLarge) {
            throw JmapException.Unreachable(error)
        }

    /** What the refusal [error] means for the login. A final one is saved, so no later process asks again. */
    private suspend fun failure(
        loginId: String,
        secret: String,
        saved: OAuthGrant,
        error: JmapException.OAuthRefused,
    ): JmapException {
        if (!error.endsTheGrant) return JmapException.Unreachable(error)
        try {
            withContext(io) { logins.replaceSecret(loginId, secret, saved.refused().encoded()) }
        } catch (ignored: LoginStoreException) {
            // The user has to sign in again all the same, and the next renewal is refused once more.
        }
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
                withContext(io) { replace(loginId, secret, renewed.encoded()) }
            } catch (error: LoginStoreException) {
                throw JmapException.Unreachable(error)
            }
        if (isSaved) return renewed
        val current = withContext(io) { logins.grant(loginId) }
        // A new sign-in may have been given the same refresh token.
        if (current?.sharesTokenWith(renewed) != true) oauth.revokeQuietly(renewed)
        return current ?: throw JmapException.CredentialsUnavailable(loginId)
    }

    // A key store can fail once, and the server may already have ended the old token.
    private fun replace(
        loginId: String,
        secret: String,
        renewed: String,
    ): Boolean =
        try {
            logins.replaceSecret(loginId, secret, renewed)
        } catch (first: LoginStoreException) {
            // A save that failed after changing what is read back would now look like a new sign-in.
            if ((logins.secret(loginId) as? LoginSecret.Found)?.value == renewed) throw first
            logins.replaceSecret(loginId, secret, renewed)
        }
}

/** Whether the refresh token or the client is no longer valid, so only a new sign-in can help. */
private val JmapException.OAuthRefused.endsTheGrant: Boolean
    get() = !isTemporary && error in setOf("invalid_grant", "invalid_client", "unauthorized_client")
