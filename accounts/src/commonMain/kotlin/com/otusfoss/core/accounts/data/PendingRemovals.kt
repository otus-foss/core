package com.otusfoss.core.accounts.data

import com.otusfoss.core.storage.StringMapStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

/** The logins whose removal began and did not finish, kept in [store] for the next start. */
internal class PendingRemovals(
    private val store: StringMapStore,
    private val io: CoroutineContext,
) {
    /** Held while a noted removal is finished and while a login is saved, so neither undoes the other. */
    val turn = Mutex()
    private val writes = Mutex()

    suspend fun ids(): Set<String> = withContext(io) { store.read().keys }

    /** Whether the note of [id] is on the device. */
    suspend fun add(id: String): Boolean = change { it + (id to "") }

    /** Whether the device no longer holds a note of [id]. */
    suspend fun drop(id: String): Boolean = change { it - id }

    private suspend fun change(edit: (Map<String, String>) -> Map<String, String>): Boolean =
        writes.withLock {
            withContext(io) {
                val saved = store.read()
                val changed = edit(saved)
                changed == saved || store.commit(changed)
            }
        }
}
