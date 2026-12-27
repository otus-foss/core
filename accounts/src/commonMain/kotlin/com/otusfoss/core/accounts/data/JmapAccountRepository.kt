package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.AccountRepository
import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.accounts.domain.AccountStorageException
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.domain.isValidUsername
import com.otusfoss.core.accounts.domain.ownAddresses
import com.otusfoss.core.jmap.JmapAuth
import com.otusfoss.core.jmap.JmapClient
import com.otusfoss.core.jmap.JmapConnections
import com.otusfoss.core.jmap.JmapException
import com.otusfoss.core.jmap.login.JmapLogin
import com.otusfoss.core.jmap.login.LoginLifecycle
import com.otusfoss.core.jmap.login.LoginLifecycleException
import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.login.LoginStoreException
import com.otusfoss.core.jmap.oauth.OAuthClient
import com.otusfoss.core.jmap.oauth.grant
import io.ktor.http.Url
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

/**
 * Verifies a server, credentials, and the app's [service], then saves the login. Nothing is saved
 * when verification fails. Each of [lifecycles] follows every login that is saved and removed. Logins
 * are read and written on [io]. The tokens of a removed login are revoked in [background], which
 * never holds the removal up.
 */
public class JmapAccountRepository(
    private val client: JmapClient,
    private val connections: JmapConnections,
    private val logins: LoginStore,
    private val service: AccountService,
    private val lifecycles: List<LoginLifecycle> = emptyList(),
    private val io: CoroutineContext = Dispatchers.IO,
    background: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : AccountRepository {
    internal val revocations = GrantRevocations(OAuthClient(client), logins, background)
    internal val connector = AccountConnector(client, connections, logins, service, lifecycles, revocations, io)

    /** Asks every login's server at once, so the list waits for the slowest server, not for each in turn. */
    override suspend fun accounts(): List<ConnectedAccount> =
        coroutineScope { storage { logins.logins() }.map { async { connected(it) } }.awaitAll() }

    override suspend fun savedAccounts(): List<ConnectedAccount> =
        storage { logins.logins() }.map { it.toConnected().copy(addressesMissing = true) }

    override suspend fun account(id: String): ConnectedAccount? {
        val login = storage { logins.logins() }.firstOrNull { it.id == id } ?: return null
        val saved = login.toConnected().copy(addressesMissing = true)
        return if (saved.ownAddresses.isEmpty()) connected(login) else saved
    }

    private suspend fun connected(login: JmapLogin): ConnectedAccount {
        val addresses = identityAddresses(login, service, connections)
        return login.toConnected().copy(emailAddresses = addresses.orEmpty(), addressesMissing = addresses == null)
    }

    override suspend fun connect(draft: JmapAccountDraft): ConnectOutcome {
        if (!isValidUsername(draft.username)) return ConnectOutcome.Failed(ConnectFailure.InvalidUsername)
        val auth = JmapAuth.Basic(draft.username, draft.password)
        return connector.connect(draft.sessionUrl, draft.username, auth, draft.trustedOrigins) { login ->
            logins.save(login, draft.password)
        }
    }

    override suspend fun checkServer(sessionUrl: String): ConnectFailure? =
        try {
            ConnectFailure.NotJmap.takeUnless { client.isJmapServer(sessionUrl) }
        } catch (error: JmapException) {
            error.toFailure()
        }

    override suspend fun remove(id: String) {
        var committed = false
        try {
            try {
                lifecycles.forEach { it.removing(id) }
            } catch (error: LoginLifecycleException) {
                throw AccountStorageException(error)
            }
            currentCoroutineContext().ensureActive()
            // Credential deletion commits the removal, so its local cleanup must finish too.
            withContext(NonCancellable) {
                val grant = connections.withoutRenewal(id) { storage { logins.grant(id).also { logins.remove(id) } } }
                committed = true
                grant?.let(revocations::revoke)
                connections.forget(id)
                // A store that cannot be written must not keep the others from dropping the account's data.
                lifecycles.map { runCatching { it.removed(id) } }.forEach { it.getOrThrow() }
            }
        } finally {
            if (!committed) withContext(NonCancellable) { stopRemoving(id) }
        }
    }

    /** Tells every lifecycle that the removal stopped, unless the login cannot be confirmed saved. */
    private suspend fun stopRemoving(id: String) {
        val saved =
            withContext(io) {
                try {
                    logins.logins().any { it.id == id }
                } catch (expected: LoginStoreException) {
                    // Keep what removal blocked while the credentials are unknown.
                    false
                }
            }
        if (saved) lifecycles.forEach { it.removeFailed(id) }
    }

    private suspend fun <T> storage(read: () -> T): T =
        withContext(io) {
            try {
                read()
            } catch (error: LoginStoreException) {
                throw AccountStorageException(error)
            }
        }
}

internal fun JmapLogin.toConnected() =
    ConnectedAccount(id, name, username, server = runCatching { Url(sessionUrl).host }.getOrDefault(sessionUrl))
