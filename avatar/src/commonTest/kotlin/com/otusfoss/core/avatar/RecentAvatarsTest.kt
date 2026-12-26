package com.otusfoss.core.avatar

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class RecentAvatarsTest {
    @Test
    fun evictsTheLeastRecentlyUsedOnceTheImagesExceedTheByteLimit() {
        val recent = RecentAvatars(maxBytes = 100, maxEntries = 10)
        recent.remember(key("a"), image(40))
        recent.remember(key("b"), image(40))
        assertNotNull(recent.recent(key("a")))
        recent.remember(key("c"), image(40))
        assertNull(recent.recent(key("b")))
        assertNotNull(recent.recent(key("a")))
        assertNotNull(recent.recent(key("c")))
    }

    @Test
    fun evictsTheLeastRecentlyUsedOnceTheEntryLimitIsExceeded() {
        val recent = RecentAvatars(maxBytes = 1_000, maxEntries = 2)
        listOf("a", "b", "c").forEach { recent.remember(key(it), miss) }
        assertNull(recent.recent(key("a")))
        assertNotNull(recent.recent(key("b")))
        assertNotNull(recent.recent(key("c")))
    }

    @Test
    fun replacedRemovedAndClearedEntriesFreeTheirBytes() {
        val recent = RecentAvatars(maxBytes = 100, maxEntries = 10)
        repeat(5) { recent.remember(key("a"), image(40)) }
        recent.remember(key("b"), image(40))
        assertNotNull(recent.recent(key("a")))
        recent.remove(key("a"))
        recent.remember(key("c"), image(40))
        assertNotNull(recent.recent(key("b")))
        recent.removeAccount("work")
        recent.remember(key("d", account = null), image(90))
        assertNotNull(recent.recent(key("d", account = null)))
        recent.clear()
        recent.remember(key("e"), image(90))
        assertNotNull(recent.recent(key("e")))
    }

    @Test
    fun aLongAddressCountsTowardTheByteLimit() {
        val recent = RecentAvatars(maxBytes = 100, maxEntries = 10)
        recent.remember(key("a"), miss)
        recent.remember(key("b".repeat(49)), miss)
        assertNotNull(recent.recent(key("a")))
        recent.remember(key("c".repeat(51)), miss)
        assertNull(recent.recent(key("a")))
        assertNull(recent.recent(key("c".repeat(51))))
    }

    @Test
    fun aLongListIsLookedUpOnceAndAccountRemovalForgetsAllOfIt() =
        runTest {
            var lookups = 0
            val service =
                AvatarService(
                    contacts =
                        ContactAvatarSource { _, _ ->
                            lookups++
                            null
                        },
                )
            val senders = List(1_000) { AvatarRequest("work", "sender$it@example.org") }
            repeat(3) { senders.forEach { service.resolve(it) } }
            assertEquals(1_000, lookups)
            service.removeAccount("work")
            senders.forEach { assertNull(service.cached(it)) }
        }

    private val miss = StoredAvatar(null, 1)

    private fun image(size: Int) = StoredAvatar(AvatarImage(ByteArray(size)), 1)

    private fun key(
        value: String,
        account: String? = "work",
    ) = AvatarCacheKey(account, value)
}
