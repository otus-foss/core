package com.otusfoss.core.accounts.data

import com.otusfoss.core.jmap.JmapJson
import com.otusfoss.core.storage.StringMapStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/**
 * Keeps the one waiting sign-in in the protected [store], because Android may end the app while the
 * browser is in front.
 */
internal class PendingSignInStore(
    private val store: StringMapStore,
) {
    suspend fun read(): PendingSignIn? =
        withContext(Dispatchers.IO) {
            try {
                store.read()[KEY]?.let { JmapJson.decodeFromString(PendingSignIn.serializer(), it) }
            } catch (expected: IllegalArgumentException) {
                null
            }
        }

    suspend fun write(pending: PendingSignIn?) {
        val entries = pending?.let { mapOf(KEY to JmapJson.encodeToString(PendingSignIn.serializer(), it)) }
        withContext(Dispatchers.IO) { store.write(entries.orEmpty()) }
    }

    private companion object {
        const val KEY = "pending"
    }
}
