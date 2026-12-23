package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.AccountRepository
import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.accounts.domain.AccountStorageException
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.domain.isValidUsername
import com.otusfoss.core.jmap.GetMethod
import com.otusfoss.core.jmap.JmapAuth
import com.otusfoss.core.jmap.JmapClient
import com.otusfoss.core.jmap.JmapConnections
import com.otusfoss.core.jmap.JmapException
import com.otusfoss.core.jmap.JmapSession
import com.otusfoss.core.jmap.JmapType
import com.otusfoss.core.jmap.login.JmapLogin
import com.otusfoss.core.jmap.login.LoginLifecycle
import com.otusfoss.core.jmap.login.LoginLifecycleException
import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.login.LoginStoreException
import io.ktor.http.Url
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject

/**
 * Verifies a server, credentials, and the app's [service], then saves the login. Nothing is saved
 * when verification fails. Each of [lifecycles] follows every login that is saved and removed.
 */
public class JmapAccountRepository(
    private val client: JmapClient,
    private val connections: JmapConnections,
    private val logins: LoginStore,
    private val service: AccountService,
    private val lifecycles: List<LoginLifecycle> = emptyList(),
) : AccountRepository {
    /** Asks every login's server at once, so the list waits for the slowest server, not for each in turn. */
    override suspend fun accounts(): List<ConnectedAccount> =
        coroutineScope { storage { logins.logins() }.map { async { connected(it) } }.awaitAll() }

    override suspend fun savedAccounts(): List<ConnectedAccount> =
        storage { logins.logins() }.map { it.toConnected().copy(addressesMissing = true) }

    private suspend fun connected(login: JmapLogin): ConnectedAccount {
        val addresses = identityAddresses(login, service, connections)
        return login.toConnected().copy(emailAddresses = addresses.orEmpty(), addressesMissing = addresses == null)
    }

    override suspend fun connect(draft: JmapAccountDraft): ConnectOutcome {
        if (!isValidUsername(draft.username)) return ConnectOutcome.Failed(ConnectFailure.InvalidUsername)
        return try {
            val auth = JmapAuth.Basic(draft.username, draft.password)
            // Ask for every host that would receive credentials, blob hosts included, before saving.
            val session = client.session(draft.sessionUrl, auth, draft.trustedOrigins, requireTrustedBlobOrigins = true)
            if (client.verifies(service, session, auth)) {
                save(draft, session)
            } else {
                ConnectOutcome.Failed(ConnectFailure.MissingService)
            }
        } catch (error: JmapException.RedirectedElsewhere) {
            ConnectOutcome.ConfirmHost(hostLabel(error.host, error.origin), error.origin)
        } catch (error: JmapException) {
            ConnectOutcome.Failed(error.toFailure())
        } catch (expected: LoginStoreException) {
            // Storage did not confirm the save; the user can retry.
            ConnectOutcome.Failed(ConnectFailure.StorageFailed)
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
                storage { logins.remove(id) }
                committed = true
                connections.forget(id)
                lifecycles.forEach { it.removed(id) }
            }
        } finally {
            if (!committed) withContext(NonCancellable) { stopRemoving(id) }
        }
    }

    /** Tells every lifecycle that the removal stopped, unless the login cannot be confirmed saved. */
    private suspend fun stopRemoving(id: String) {
        val saved =
            withContext(Dispatchers.IO) {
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
        withContext(Dispatchers.IO) {
            try {
                read()
            } catch (error: LoginStoreException) {
                throw AccountStorageException(error)
            }
        }

    /**
     * A started save always finishes with its follow-ups, so a cancel cannot leave a stored password
     * behind a stale connection. The caller still sees the cancellation.
     */
    private suspend fun save(
        draft: JmapAccountDraft,
        session: JmapSession,
    ): ConnectOutcome {
        currentCoroutineContext().ensureActive()
        return withContext(NonCancellable) {
            val login = withContext(Dispatchers.IO) { saveLogin(draft, session) }
            connections.forget(login.id)
            lifecycles.forEach { it.connected(login.id) }
            ConnectOutcome.Connected(login.toConnected())
        }
    }

    /** Stores the login for [draft]; reconnecting the same user on the same server replaces its login. */
    private fun saveLogin(
        draft: JmapAccountDraft,
        session: JmapSession,
    ): JmapLogin {
        val existing =
            logins.logins().firstOrNull { it.username == draft.username && it.sessionUrl == draft.sessionUrl }
        val login =
            JmapLogin(
                id = existing?.id ?: "${draft.username} ${draft.sessionUrl}",
                sessionUrl = draft.sessionUrl,
                username = draft.username,
                name = session.accountName(service) ?: draft.username,
                trustedOrigins = draft.trustedOrigins,
            )
        logins.save(login, draft.password)
        return login
    }
}

/** A readable session can still deny [service]; confirm its API answers before saving. */
private suspend fun JmapClient.verifies(
    service: AccountService,
    session: JmapSession,
    auth: JmapAuth,
): Boolean {
    val accountId = session.accountFor(service.capability) ?: return false
    val probe = JmapType(service.probeType, service.capability, JsonObject.serializer())
    request(session, auth) { call(GetMethod(probe, accountId, properties = listOf("id"))) }
    return true
}

/** The name [session] gives the account that offers [service], unless it is blank. */
private fun JmapSession.accountName(service: AccountService): String? =
    accountFor(service.capability)?.let { accounts[it]?.name }?.ifBlank { null }

internal fun JmapException.toFailure(): ConnectFailure =
    when (this) {
        is JmapException.Unauthorized -> ConnectFailure.WrongCredentials
        is JmapException.Forbidden -> ConnectFailure.NotPermitted
        is JmapException.NotJmap, is JmapException.TooManyRedirects -> ConnectFailure.NotJmap
        is JmapException.Unsupported -> ConnectFailure.MissingService
        is JmapException.Unreachable -> ConnectFailure.Unreachable
        is JmapException.InsecureUrl -> ConnectFailure.Insecure
        else -> ConnectFailure.ServerError
    }

private fun JmapLogin.toConnected() =
    ConnectedAccount(id, name, username, server = runCatching { Url(sessionUrl).host }.getOrDefault(sessionUrl))

/**
 * [host] as the user should see it before trusting [origin]: with the port when it is not the
 * scheme's default, since approving trusts that port alone and another port may run another service.
 */
internal fun hostLabel(
    host: String,
    origin: String,
): String {
    val port = origin.substringAfterLast(':')
    val defaultPort = if (origin.startsWith("http://")) "80" else "443"
    return if (port == defaultPort) host else "$host:$port"
}
