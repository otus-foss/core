package com.otusfoss.core.avatar.ui.presentation

import com.otusfoss.core.avatar.AvatarMark
import com.otusfoss.core.avatar.AvatarStyle
import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.OwnAvatarException
import com.otusfoss.core.avatar.OwnAvatarFailure
import com.otusfoss.core.avatar.OwnAvatars
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.avatar.generatedAvatar
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class OwnAvatarsStateTest {
    private val account = OwnAccount("ada", "Ada", listOf("ada@example.org"))
    private val first = styled("AL")
    private val second = styled("AD")

    @Test
    fun quickSavesRunOneAtATimeAndKeepTheNewest() =
        runTest {
            val server = GatedAvatars()
            val state = OwnAvatarsState(server, photos = null, this)
            state.save(account, "ada@example.org", first)
            state.save(account, "ada@example.org", second)
            advanceUntilIdle()
            assertEquals(1, server.waiting.size)
            server.waiting.removeFirst().complete(Unit)
            advanceUntilIdle()
            assertEquals(second.style, state.avatar(account, "ada@example.org")?.style)
            server.waiting.removeFirst().complete(Unit)
            advanceUntilIdle()
            assertEquals(1, server.mostAtOnce)
            assertEquals(second.style, state.avatar(account, "ada@example.org")?.style)
        }

    @Test
    fun aFailedSaveGoesBackToTheLastSavedAvatar() =
        runTest {
            val server = GatedAvatars()
            val state = OwnAvatarsState(server, photos = null, this)
            state.save(account, "ada@example.org", first)
            state.save(account, "ada@example.org", second)
            advanceUntilIdle()
            server.waiting.removeFirst().complete(Unit)
            advanceUntilIdle()
            server.failing = true
            server.waiting.removeFirst().complete(Unit)
            advanceUntilIdle()
            assertEquals(first.style, state.avatar(account, "ada@example.org")?.style)
            assertNotNull(state.error)
        }

    @Test
    fun oneAvatarForEveryAddressReachesEachAccountThatHasIt() =
        runTest {
            val state = OwnAvatarsState(GatedAvatars(), photos = null, this)
            val grace = OwnAccount("grace", "Grace", listOf("grace@example.org", "hello@example.org"))
            val accounts = listOf(account, grace)
            state.saveAll(accounts, listOf("ada@example.org", "hello@example.org"), first)
            assertEquals(first.style, state.avatar(account, "ada@example.org")?.style)
            assertEquals(first.style, state.avatar(grace, "hello@example.org")?.style)
            assertNull(state.avatar(grace, "grace@example.org"))
            assertEquals(listOf("ada@example.org", "hello@example.org"), state.replaced(accounts, second))
            coroutineContext.cancelChildren()
        }

    @Test
    fun anAddressSaysWhichKindOfAvatarItHas() =
        runTest {
            val state = OwnAvatarsState(GatedAvatars(), photos = null, this)
            assertEquals("Letters", state.kind(account, "ada@example.org"))
            state.save(account, "ada@example.org", ContactAvatar.Styled(AvatarStyle("Blue", AvatarMark.Icon("work"))))
            assertEquals("Icon", state.kind(account, "ada@example.org"))
            coroutineContext.cancelChildren()
        }

    @Test
    fun onlyTheAddressesOnOneCardAreNamedAsSharingIt() =
        runTest {
            val cards = mapOf("ada@example.org" to "c", "countess@example.org" to "c", "work@example.org" to "d")
            val server =
                object : OwnAvatars by GatedAvatars() {
                    override suspend fun cardOf(
                        accountKey: String,
                        email: String,
                    ) = cards[email]
                }
            val state = OwnAvatarsState(server, photos = null, this)
            val all = OwnAccount("ada", "Ada", cards.keys.toList() + "new@example.org")
            assertEquals(listOf(setOf("ada@example.org", "countess@example.org")), state.sharedCards(listOf(all)))
        }

    private fun styled(letters: String) = ContactAvatar.Styled(AvatarStyle("Blue", AvatarMark.Letters(letters)))
}

/** Holds each save until the test completes its gate, and keeps the last saved avatar. */
private class GatedAvatars : OwnAvatars {
    val waiting = ArrayDeque<CompletableDeferred<Unit>>()
    var failing = false
    var mostAtOnce = 0
    private var running = 0
    private var stored: ContactAvatar? = null

    override suspend fun avatar(
        accountKey: String,
        email: String,
        name: String,
    ) = ResolvedAvatar(generatedAvatar(name, email), style = (stored as? ContactAvatar.Styled)?.style)

    override suspend fun save(
        accountKey: String,
        email: String,
        name: String,
        avatar: ContactAvatar?,
    ) {
        running++
        mostAtOnce = maxOf(mostAtOnce, running)
        try {
            val gate = CompletableDeferred<Unit>()
            waiting += gate
            gate.await()
            if (failing) throw OwnAvatarException(OwnAvatarFailure.Failed)
            stored = avatar
        } finally {
            running--
        }
    }
}
