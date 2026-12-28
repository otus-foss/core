package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.AccountStorageException
import com.otusfoss.core.jmap.JmapConnections
import com.otusfoss.core.jmap.login.LoginLifecycle
import com.otusfoss.core.jmap.login.LoginLifecycleException
import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.login.LoginStoreException
import com.otusfoss.core.jmap.oauth.grant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

/**
 * Removes a login and what each of [lifecycles] keeps for it. The removal is noted in [pending] before
 * its first step, so that one the process did not live to finish runs again at the next start.
 */
internal class AccountRemover(
    private val connections: JmapConnections,
    private val logins: LoginStore,
    private val lifecycles: List<LoginLifecycle>,
    val revocations: GrantRevocations,
    private val pending: PendingRemovals,
    private val io: CoroutineContext,
) {
    suspend fun remove(id: String) {
        // A removal goes on without its note, since a full disk must not keep an account.
        pending.add(id)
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
                cleanUp(id)
            }
        } finally {
            if (!committed) withContext(NonCancellable) { stopRemoving(id) }
        }
    }

    /** Runs [save], which saves the login [id] anew, so that a removal noted for it before never runs. */
    suspend fun <T> savingAnew(
        id: String,
        save: suspend () -> T,
    ): T =
        pending.turn.withLock {
            if (!pending.drop(id)) throw LoginStoreException("A noted removal could not be cleared.")
            save()
        }

    /**
     * Finishes the noted removals. One that fails keeps its note for the next start, unless its login
     * is still saved, which then stays listed for the user to remove again.
     */
    suspend fun finishPending() {
        pending.ids().forEach { id ->
            pending.turn.withLock {
                // Signing in again meanwhile drops the note.
                if (id in pending.ids()) {
                    runCatching { finish(id) }.onFailure { if (it is CancellationException) throw it }
                }
            }
        }
    }

    private suspend fun finish(id: String) {
        if (storage { logins.logins() }.any { it.id == id }) remove(id) else cleanUp(id)
    }

    /** What is left once the credentials are gone. Every step can run again. */
    private suspend fun cleanUp(id: String) {
        connections.forget(id)
        // A store that cannot be written must not keep the others from dropping the account's data.
        lifecycles.map { runCatching { it.removed(id) } }.forEach { it.getOrThrow() }
        pending.drop(id)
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
        if (saved) {
            pending.drop(id)
            lifecycles.forEach { it.removeFailed(id) }
        }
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
