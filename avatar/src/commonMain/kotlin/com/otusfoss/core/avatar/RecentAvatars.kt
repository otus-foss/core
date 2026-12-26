package com.otusfoss.core.avatar

/**
 * The lookup results used last, held to [maxBytes] of images and keys and to [maxEntries]. Keys count
 * because a sender's address, which is part of its key, can have any length.
 */
internal class RecentAvatars(
    private val maxBytes: Long,
    private val maxEntries: Int,
) {
    private val entries = linkedMapOf<AvatarCacheKey, StoredAvatar>()
    private var bytes = 0L

    /** The entry for [key], moved to the end so the least recently used one is evicted first. */
    fun recent(key: AvatarCacheKey): StoredAvatar? {
        val entry = entries.remove(key) ?: return null
        entries[key] = entry
        return entry
    }

    fun remember(
        key: AvatarCacheKey,
        entry: StoredAvatar,
    ) {
        remove(key)
        entries[key] = entry
        bytes += bytesOf(key, entry)
        while (bytes > maxBytes || entries.size > maxEntries) remove(entries.keys.first())
    }

    fun remove(key: AvatarCacheKey) {
        val removed = entries.remove(key) ?: return
        bytes -= bytesOf(key, removed)
    }

    fun removeAccount(account: String) {
        entries.keys.filter { it.account == account }.forEach(::remove)
    }

    fun clear() {
        entries.clear()
        bytes = 0
    }

    private fun bytesOf(
        key: AvatarCacheKey,
        entry: StoredAvatar,
    ): Long = key.value.length.toLong() * Char.SIZE_BYTES + (entry.image?.bytes?.size ?: 0)
}
