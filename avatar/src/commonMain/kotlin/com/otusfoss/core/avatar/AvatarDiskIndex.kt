package com.otusfoss.core.avatar

/**
 * The size and creation time of each record file of a [FileAvatarStore], by file name. The store
 * reads the sizes from disk once, so a write finds the records to prune without opening every other
 * one. It reads the creation times when the first prune needs them.
 */
internal class AvatarDiskIndex(
    private val maxBytes: Long,
    private val maxEntries: Int,
) {
    private val records = mutableMapOf<String, IndexedRecord>()
    private var bytes = 0L

    fun put(
        name: String,
        size: Long,
        created: Lazy<Long>,
    ) {
        remove(name)
        records[name] = IndexedRecord(size, created)
        bytes += size
    }

    fun remove(name: String) {
        val removed = records.remove(name) ?: return
        bytes -= removed.size
    }

    fun clear() {
        records.clear()
        bytes = 0
    }

    /**
     * Once a limit is exceeded, removes the oldest records until a sixteenth of both limits is free, and
     * returns their names. The free room keeps the next processes from reading every creation time again.
     */
    fun prune(): List<String> {
        if (fits(maxBytes, maxEntries)) return emptyList()
        val oldest = records.entries.sortedBy { it.value.created.value }.map { it.key }
        val pruned = mutableListOf<String>()
        for (name in oldest) {
            if (fits(maxBytes - maxBytes / SPARE_PART, maxEntries - maxEntries / SPARE_PART)) break
            remove(name)
            pruned += name
        }
        return pruned
    }

    private fun fits(
        maxBytes: Long,
        maxEntries: Int,
    ) = bytes <= maxBytes && records.size <= maxEntries

    private class IndexedRecord(
        val size: Long,
        val created: Lazy<Long>,
    )

    private companion object {
        const val SPARE_PART = 16
    }
}
