package com.otusfoss.core.avatar

import com.otusfoss.core.jmap.JmapException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Coalesces fetches while serializing persistent IO and invalidation separately from metadata. */
internal class AvatarLookupCache(
    private val store: AvatarStore,
    maxBytes: Long,
    maxEntries: Int,
    private val lifetime: Long,
    private val now: () -> Long,
) {
    private val lock = Mutex()
    private val storageLock = Mutex()
    private val entries = RecentAvatars(maxBytes, maxEntries)
    private val pending = mutableMapOf<AvatarCacheKey, Lookup>()
    private var generation = 0L

    suspend fun begin(): Long = lock.withLock { generation }

    suspend fun peek(key: AvatarCacheKey): StoredAvatar? = storageLock.withLock { peekStored(key) }

    /**
     * A miss found for [key] is fresh for [missLifetime], capped at the cache lifetime. When [fetch] throws
     * [JmapException.Unreachable], this returns what is stored, or a miss, and stores nothing.
     */
    suspend fun load(
        key: AvatarCacheKey,
        started: Long,
        missLifetime: Long = MISS_LIFETIME,
        fetch: suspend () -> StoredAvatar?,
    ): StoredAvatar {
        while (true) {
            var owner = false
            val lookup =
                lock.withLock {
                    val cached = entries.recent(key)
                    if (cached != null && cached.isFresh(now(), lifetime, missLifetime)) return cached
                    if (started != generation) {
                        owner = true
                        Lookup(started)
                    } else {
                        pending.getOrPut(key) {
                            owner = true
                            Lookup(started)
                        }
                    }
                }
            val result = if (owner) fetchShared(key, lookup, missLifetime, fetch) else lookup.result.await()
            if (result != null) return result
        }
    }

    suspend fun clear(account: String? = null) {
        storageLock.withLock {
            lock.withLock {
                generation++
                if (account == null) {
                    entries.clear()
                    pending.clear()
                } else {
                    entries.removeAccount(account)
                    pending.keys.removeAll { it.account == account }
                }
            }
            if (account == null) store.clear() else store.removeAccount(account)
        }
    }

    /**
     * Stores [entry] for [key] as current, such as an avatar the user just saved. Lookups that
     * started earlier can no longer overwrite it. False, with nothing written, when lookups already
     * find the same avatar.
     */
    suspend fun put(
        key: AvatarCacheKey,
        entry: StoredAvatar,
    ): Boolean =
        storageLock.withLock {
            val known = peekStored(key)
            if (known != null && known.shows(entry) && known.isFresh(now(), lifetime, lifetime)) return false
            val current = entry.copy(created = now())
            lock.withLock {
                generation++
                pending.remove(key)
                entries.remember(key, current)
            }
            store.write(key, current)
            true
        }

    /**
     * Makes the next lookup of [key] fetch again, and stops lookups that started earlier from
     * storing their result. The stored record stays as a stale miss rather than an old image, so a
     * removed photo is not brought back when the fetch finds nothing.
     */
    suspend fun expire(key: AvatarCacheKey) {
        storageLock.withLock {
            lock.withLock {
                generation++
                pending.remove(key)
                entries.remove(key)
            }
            store.write(key, StoredAvatar(null, EXPIRED))
        }
    }

    private suspend fun fetchShared(
        key: AvatarCacheKey,
        lookup: Lookup,
        missLifetime: Long,
        fetch: suspend () -> StoredAvatar?,
    ): StoredAvatar {
        var result: StoredAvatar? = null
        try {
            val saved =
                storageLock.withLock {
                    if (lock.withLock { generation == lookup.generation }) peekStored(key) else null
                }
            if (saved != null && saved.isFresh(now(), lifetime, missLifetime)) {
                result = saved
                return saved
            }
            var answered = true
            val fetched =
                try {
                    fetch()
                } catch (_: JmapException.Unreachable) {
                    answered = false
                    null
                }
            // A failed or empty fetch keeps the stale result rather than dropping a known avatar.
            val entry = (fetched ?: saved)?.copy(created = now()) ?: StoredAvatar(null, now())
            if (answered) storeFetched(key, lookup, entry)
            result = entry
            return entry
        } finally {
            withContext(NonCancellable) {
                lock.withLock { if (pending[key] === lookup) pending.remove(key) }
            }
            lookup.result.complete(result)
        }
    }

    private suspend fun storeFetched(
        key: AvatarCacheKey,
        lookup: Lookup,
        entry: StoredAvatar,
    ) {
        storageLock.withLock {
            val current =
                lock.withLock {
                    val unchanged = generation == lookup.generation
                    if (unchanged) entries.remember(key, entry)
                    unchanged
                }
            if (current) store.write(key, entry)
        }
    }

    /** Storage lock held; metadata lock never covers disk IO or network work. */
    private suspend fun peekStored(key: AvatarCacheKey): StoredAvatar? {
        val cached = lock.withLock { entries.recent(key) }
        if (cached != null) return cached
        val stored = store.read(key)
        if (stored != null) lock.withLock { entries.remember(key, stored) }
        return stored
    }

    private class Lookup(
        val generation: Long,
        val result: CompletableDeferred<StoredAvatar?> = CompletableDeferred(),
    )

    private companion object {
        /** A creation time old enough that the record never counts as fresh. */
        const val EXPIRED = 0L
    }
}

/** Whether this entry and [other] draw the same avatar. */
private fun StoredAvatar.shows(other: StoredAvatar): Boolean =
    style == other.style && image?.bytes.contentEquals(other.image?.bytes)

/** Whether this entry is younger than [lifetime] at [now], or than [missLifetime] too for a miss. */
private fun StoredAvatar.isFresh(
    now: Long,
    lifetime: Long,
    missLifetime: Long,
): Boolean {
    val age = now - created
    val ttl = if (image == null && style == null) minOf(lifetime, missLifetime) else lifetime
    return age >= 0 && age < ttl
}

/** How long a lookup that found nothing is kept, unless the caller asks for longer. */
internal const val MISS_LIFETIME = 5 * 60 * 1000L
