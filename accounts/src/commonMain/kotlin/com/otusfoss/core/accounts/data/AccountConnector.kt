package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.jmap.GetMethod
import com.otusfoss.core.jmap.JmapAuth
import com.otusfoss.core.jmap.JmapClient
import com.otusfoss.core.jmap.JmapConnections
import com.otusfoss.core.jmap.JmapException
import com.otusfoss.core.jmap.JmapSession
import com.otusfoss.core.jmap.JmapType
import com.otusfoss.core.jmap.login.AuthMethod
import com.otusfoss.core.jmap.login.JmapLogin
import com.otusfoss.core.jmap.login.LoginLifecycle
import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.login.LoginStoreException
import com.otusfoss.core.jmap.oauth.grant
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlin.coroutines.CoroutineContext

/** Checks that credentials work for the app's [service], then saves a login with them on [io]. */
internal class AccountConnector(
    private val client: JmapClient,
    private val connections: JmapConnections,
    private val logins: LoginStore,
    private val service: AccountService,
    private val lifecycles: List<LoginLifecycle>,
    private val remover: AccountRemover,
    private val io: CoroutineContext,
) {
    /**
     * Connects to [sessionUrl] with [auth]. [store] saves the login it is given together
     * with its secret; it only runs once the server accepted [auth].
     */
    suspend fun connect(
        sessionUrl: String,
        username: String?,
        auth: JmapAuth,
        trustedOrigins: Set<String>,
        store: (JmapLogin) -> Unit,
    ): ConnectOutcome =
        try {
            // Ask for every host that would receive credentials, blob hosts included, before saving.
            val session = client.session(sessionUrl, auth, trustedOrigins, requireTrustedBlobOrigins = true)
            if (verifyService(session, auth)) {
                save(login(sessionUrl, username, trustedOrigins, session), store)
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

    /** A readable session can still deny the service; confirm its API answers before saving. */
    private suspend fun verifyService(
        session: JmapSession,
        auth: JmapAuth,
    ): Boolean {
        val accountId = session.accountFor(service.capability) ?: return false
        val probe = JmapType(service.probeType, service.capability, JsonObject.serializer())
        client.request(session, auth) { call(GetMethod(probe, accountId, properties = listOf("id"))) }
        return true
    }

    /**
     * A started save always finishes with its follow-ups, so a cancel cannot leave a stored password
     * behind a stale connection. The caller still sees the cancellation.
     */
    private suspend fun save(
        login: JmapLogin,
        store: (JmapLogin) -> Unit,
    ): ConnectOutcome {
        currentCoroutineContext().ensureActive()
        return withContext(NonCancellable) {
            val saved = withContext(io) { login.replacingSaved() }
            remover.savingAnew(saved.id) { replace(saved, store) }
        }
    }

    private suspend fun replace(
        saved: JmapLogin,
        store: (JmapLogin) -> Unit,
    ): ConnectOutcome {
        val replaced =
            connections.withoutRenewal(saved.id) {
                withContext(io) {
                    val replaced = logins.grant(saved.id)
                    store(saved)
                    replaced
                }
            }
        connections.forget(saved.id)
        replaced?.let(remover.revocations::revoke)
        lifecycles.forEach { it.connected(saved.id) }
        return ConnectOutcome.Connected(saved.toConnected())
    }

    /** Signing in again as the same user on the same server replaces that login. */
    private fun JmapLogin.replacingSaved(): JmapLogin {
        val existing =
            logins
                .logins()
                .filter { it.sessionUrl == sessionUrl && isSameUserAs(it) }
                .maxByOrNull { it.username == username }
        // No typed username holds a colon, so a shown account name and its id cannot spell one.
        val user = if (accountId == null) username else "$username:$accountId"
        return copy(id = existing?.id ?: "$user $sessionUrl")
    }

    /**
     * Whether [saved], on the same server, signs in the same user. Without a username from the server
     * the account id tells, whatever the account is called now. A browser sign-in has the server's
     * username, which a typed one may spell differently.
     */
    private fun JmapLogin.isSameUserAs(saved: JmapLogin): Boolean =
        when {
            accountId != null || saved.accountId != null -> accountId == saved.accountId
            username == saved.username -> true
            method == AuthMethod.OAuth -> username == saved.sessionUsername
            else -> saved.method == AuthMethod.OAuth && sessionUsername == saved.username
        }

    /**
     * The login to save. Without a typed [username], the one the server gives is used. RFC 8620,
     * section 2, lets it give none; then the account's name is shown and its id tells logins apart.
     */
    private fun login(
        sessionUrl: String,
        username: String?,
        trustedOrigins: Set<String>,
        session: JmapSession,
    ): JmapLogin {
        val accountId = session.accountFor(service.capability)
        val name = session.accounts[accountId]?.name?.ifBlank { null }
        val known = username ?: session.username.ifBlank { null }
        val user = known ?: name ?: throw JmapException.NotJmap("no username")
        return JmapLogin(
            id = "",
            sessionUrl,
            user,
            name ?: user,
            trustedOrigins,
            method = if (username == null) AuthMethod.OAuth else AuthMethod.Basic,
            accountId = accountId.takeIf { known == null },
            sessionUsername = session.username.ifBlank { null },
        )
    }
}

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
