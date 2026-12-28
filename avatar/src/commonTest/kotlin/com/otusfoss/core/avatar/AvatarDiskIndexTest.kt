package com.otusfoss.core.avatar

import kotlin.test.Test
import kotlin.test.assertEquals

class AvatarDiskIndexTest {
    @Test
    fun prunesTheOldestRecordsOnlyOnceTheEntryLimitIsExceeded() {
        val index = AvatarDiskIndex(maxBytes = 1_000, maxEntries = 2)
        index.put("b", size = 10, created = lazyOf(2))
        index.put("a", size = 10, created = lazyOf(1))
        assertEquals(emptyList(), index.prune())
        index.put("c", size = 10, created = lazyOf(3))
        assertEquals(listOf("a"), index.prune())
        assertEquals(emptyList(), index.prune())
    }

    @Test
    fun prunesByTotalSizeAndCountsAReplacedRecordOnce() {
        val index = AvatarDiskIndex(maxBytes = 25, maxEntries = 10)
        index.put("a", size = 10, created = lazyOf(1))
        index.put("b", size = 10, created = lazyOf(2))
        index.put("a", size = 12, created = lazyOf(5))
        assertEquals(emptyList(), index.prune())
        index.put("c", size = 10, created = lazyOf(3))
        assertEquals(listOf("b"), index.prune())
    }

    @Test
    fun removedAndClearedRecordsFreeTheirSpace() {
        val index = AvatarDiskIndex(maxBytes = 20, maxEntries = 10)
        index.put("a", size = 10, created = lazyOf(1))
        index.put("b", size = 10, created = lazyOf(2))
        index.remove("a")
        index.remove("missing")
        index.put("c", size = 10, created = lazyOf(3))
        assertEquals(emptyList(), index.prune())
        index.clear()
        index.put("d", size = 20, created = lazyOf(4))
        assertEquals(emptyList(), index.prune())
    }

    @Test
    fun readsTheAgesOnlyWhenRecordsMustGo() {
        val read = mutableListOf<String>()
        val index = AvatarDiskIndex(maxBytes = 1_000, maxEntries = 2)

        fun put(
            name: String,
            created: Long,
        ) = index.put(
            name,
            size = 10,
            created =
                lazy {
                    read += name
                    created
                },
        )
        put("a", created = 2)
        put("b", created = 1)
        assertEquals(emptyList(), index.prune())
        assertEquals(emptyList(), read)
        put("c", created = 3)
        assertEquals(listOf("b"), index.prune())
        put("d", created = 4)
        assertEquals(listOf("a"), index.prune())
        assertEquals(listOf("a", "b", "c", "d"), read.sorted())
    }

    @Test
    fun aPruneLeavesRoomSoTheNextProcessReadsNoAges() {
        val index = AvatarDiskIndex(maxBytes = 1_000, maxEntries = 32)
        repeat(33) { index.put("$it", size = 10, created = lazyOf(it.toLong())) }
        assertEquals(listOf("0", "1", "2"), index.prune())
        val next = AvatarDiskIndex(maxBytes = 1_000, maxEntries = 32)
        repeat(30) { next.put("$it", size = 10, created = lazy { error("Read an age with room left") }) }
        next.put("new", size = 10, created = lazyOf(40))
        next.put("newer", size = 10, created = lazyOf(41))
        assertEquals(emptyList(), next.prune())
    }
}
