package com.otusfoss.core.jmap

import com.otusfoss.core.jmap.login.AuthMethod
import com.otusfoss.core.jmap.login.JmapLogin
import com.otusfoss.core.jmap.login.LoginSecret
import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.login.LoginStoreException
import com.otusfoss.core.jmap.oauth.OAuthClient
import com.otusfoss.core.jmap.oauth.OAuthRenewals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlin.coroutines.CoroutineContext
import kotlin.time.Clock

/**
 * One shared [JmapConnection] per saved login. Call [forget] after a login is replaced or removed.
 * Saved logins and their secrets are read on [io], off the main thread.
 */
public class JmapConnections(
    private val client: JmapClient,
    private val logins: LoginStore,
    private val io: CoroutineContext = Dispatchers.IO,
    private val clock: Clock = Clock.System,
) {
    private val renewals = OAuthRenewals(OAuthClient(client, clock), logins, io, clock)
    private val lock = Mutex()
    private val open = mutableMapOf<String, JmapConnection>()

    /** Throws [JmapException.CredentialsUnavailable] when the saved secret is missing or unreadable. */
    public suspend fun connection(login: JmapLogin): JmapConnection =
        lock.withLock {
            val current = open[login.id]
            if (current != null) return@withLock current
            val connection = create(login)
            open[login.id] = connection
            connection
        }

    /**
     * The account of [login] that offers [capability], with its connection and session. Throws
     * [JmapException.Unsupported] when no account of the login offers it.
     */
    public suspend fun account(
        login: JmapLogin,
        capability: String,
    ): JmapLoginAccount {
        val connection = connection(login)
        val session = connection.session()
        val id = session.accountFor(capability) ?: throw JmapException.Unsupported(capability)
        return JmapLoginAccount(login, connection, session, id)
    }

    /** [account] for the saved login [loginId], or null once that login was removed. */
    public suspend fun account(
        loginId: String,
        capability: String,
    ): JmapLoginAccount? = savedLogins().firstOrNull { it.id == loginId }?.let { account(it, capability) }

    /**
     * Every account of the saved login [loginId] that offers [capability], the primary one first,
     * such as the user's own calendars and those shared with them. Empty when the login has none or
     * was removed.
     */
    public suspend fun accounts(
        loginId: String,
        capability: String,
    ): List<JmapLoginAccount> {
        val login = savedLogins().firstOrNull { it.id == loginId } ?: return emptyList()
        val connection = connection(login)
        val session = connection.session()
        val primary = session.accountFor(capability)
        return session.accounts
            .filterValues { capability in it.capabilities }
            .keys
            .sortedByDescending { it == primary }
            .map { JmapLoginAccount(login, connection, session, it) }
    }

    /** The saved logins. Throws [LoginStoreException] when they cannot be read. */
    public suspend fun savedLogins(): List<JmapLogin> = withContext(io) { logins.logins() }

    public suspend fun forget(loginId: String) {
        lock.withLock { open.remove(loginId) }
    }

    /**
     * Runs [change] while the tokens of [loginId] are not being renewed, so the grant it reads is
     * still the newest one when it replaces or removes the login.
     */
    public suspend fun <T> withoutRenewal(
        loginId: String,
        change: suspend () -> T,
    ): T = renewals.between(loginId, change)

    // The caller may have read [asked] before a new sign-in, and its method would not fit the new secret.
    private suspend fun create(asked: JmapLogin): JmapConnection {
        val (login, secret) =
            withContext(io) { (logins.logins().firstOrNull { it.id == asked.id } ?: asked) to logins.secret(asked.id) }
        if (secret !is LoginSecret.Found) throw JmapException.CredentialsUnavailable(login.id)
        val credentials =
            when (login.method) {
                AuthMethod.OAuth -> RenewedCredentials(login.id, renewals) { it.isEnding(clock.now()) }
                AuthMethod.Basic, AuthMethod.Bearer -> FixedCredentials(login.auth(secret.value))
            }
        return JmapConnection(client, login.sessionUrl, credentials, login.trustedOrigins)
    }
}

/** One saved login's connection, its session, and the [id] of one of its accounts. */
public class JmapLoginAccount(
    public val login: JmapLogin,
    public val connection: JmapConnection,
    public val session: JmapSession,
    public val id: String,
) {
    /** What the session says of this account, such as its name and whether it is read-only or personal. */
    public val details: JmapAccount get() = session.accounts.getValue(id)

    /** This account's object for [capability] read as [serializer]; see [JmapSession.accountCapability]. */
    public fun <T> capability(
        capability: String,
        serializer: KSerializer<T>,
    ): T? = session.accountCapability(id, capability, serializer)
}
