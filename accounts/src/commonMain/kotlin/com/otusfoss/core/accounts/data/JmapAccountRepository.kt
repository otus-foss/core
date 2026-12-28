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
import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.login.LoginStoreException
import com.otusfoss.core.jmap.oauth.OAuthClient
import com.otusfoss.core.storage.InMemoryStringMapStore
import com.otusfoss.core.storage.StringMapStore
import io.ktor.http.Url
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

/**
 * Verifies a server, credentials, and the app's [service], then saves the login. Nothing is saved
 * when verification fails. Each of [lifecycles] follows every login that is saved and removed. Logins
 * are read and written on [io]. The tokens of a removed login are revoked in [background], which
 * never holds the removal up. A removal under way is noted in [removals], which the app keeps on the
 * device, so that [finishRemovals] can finish it in a later process.
 */
public class JmapAccountRepository(
    private val client: JmapClient,
    private val connections: JmapConnections,
    private val logins: LoginStore,
    private val service: AccountService,
    private val lifecycles: List<LoginLifecycle> = emptyList(),
    private val io: CoroutineContext = Dispatchers.IO,
    background: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    removals: StringMapStore = InMemoryStringMapStore(),
) : AccountRepository {
    internal val revocations = GrantRevocations(OAuthClient(client), logins, background)
    private val pending = PendingRemovals(removals, io)
    private val remover = AccountRemover(connections, logins, lifecycles, revocations, pending, io)
    internal val connector = AccountConnector(client, connections, logins, service, lifecycles, remover, io)

    /** Asks every login's server at once, so the list waits for the slowest server, not for each in turn. */
    override suspend fun accounts(): List<ConnectedAccount> =
        coroutineScope { savedLogins().map { async { connected(it) } }.awaitAll() }

    override suspend fun savedAccounts(): List<ConnectedAccount> =
        savedLogins().map { it.toConnected().copy(addressesMissing = true) }

    override suspend fun account(id: String): ConnectedAccount? {
        val login = savedLogins().firstOrNull { it.id == id } ?: return null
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

    override suspend fun remove(id: String): Unit = remover.remove(id)

    override suspend fun finishRemovals(): Unit = remover.finishPending()

    /** The saved logins, without those whose removal is still being finished. */
    private suspend fun savedLogins(): List<JmapLogin> {
        val going = pending.ids()
        return storage { logins.logins() }.filterNot { it.id in going }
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
