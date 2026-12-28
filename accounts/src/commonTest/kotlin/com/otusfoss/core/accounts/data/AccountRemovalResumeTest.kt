package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.testing.MailService
import com.otusfoss.core.accounts.testing.TestLifecycle
import com.otusfoss.core.accounts.testing.stalwartLike
import com.otusfoss.core.jmap.JmapClient
import com.otusfoss.core.jmap.JmapConnections
import com.otusfoss.core.jmap.login.InMemoryLoginStore
import com.otusfoss.core.jmap.login.JmapLogin
import com.otusfoss.core.jmap.login.LoginLifecycle
import com.otusfoss.core.storage.InMemoryStringMapStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class AccountRemovalResumeTest {
    private val login = JmapLogin("ada", "https://mail.example.org/jmap", "ada@example.org", "Ada")
    private val logins = InMemoryLoginStore().apply { save(login, "secret") }

    /** What stays on the device from one process to the next. */
    private val notes = InMemoryStringMapStore()
    private val client =
        JmapClient(stalwartLike { """{"methodResponses":[["Mailbox/get",{"list":[],"state":"s"},"c0"]]}""" })
    private val steps = mutableListOf<String>()
    private val recording =
        TestLifecycle(
            onRemoving = { steps += "removing $it" },
            onRemoved = { steps += "removed $it" },
        )

    /** The repository of a new process, over what the one before left on the device. */
    private fun process(vararg lifecycles: LoginLifecycle): JmapAccountRepository =
        JmapAccountRepository(
            client,
            JmapConnections(client, logins),
            logins,
            MailService,
            lifecycles.toList(),
            removals = notes,
        )

    private fun noted() = notes.read().keys

    @Test
    fun aRemovalIsNotedFromItsFirstStepToItsLast() =
        runTest {
            val seen = mutableListOf<Set<String>>()
            val watching = TestLifecycle(onRemoving = { seen += noted() }, onRemoved = { seen += noted() })

            process(watching).remove(login.id)

            assertEquals(listOf(setOf(login.id), setOf(login.id)), seen)
            assertEquals(emptySet(), noted())
        }

    @Test
    fun aRemovalCutOffBeforeTheLoginWentRunsWholeAtTheNextStart() =
        runTest {
            notes.write(mapOf(login.id to ""))

            process(recording).finishRemovals()

            assertEquals(emptyList(), logins.logins())
            assertEquals(listOf("removing ada", "removed ada"), steps)
            assertEquals(emptySet(), noted())
        }

    @Test
    fun aRemovalCutOffAfterTheLoginWentDropsWhatItLeft() =
        runTest {
            logins.remove(login.id)
            notes.write(mapOf(login.id to ""))

            process(recording).finishRemovals()

            assertEquals(listOf("removed ada"), steps)
            assertEquals(emptySet(), noted())
        }

    @Test
    fun aCleanUpThatFailedRunsAgainAtTheNextStart() =
        runTest {
            val full = TestLifecycle(onRemoved = { error("disk full") })
            assertFailsWith<IllegalStateException> { process(full).remove(login.id) }
            assertEquals(setOf(login.id), noted())

            process(recording).finishRemovals()

            assertEquals(listOf("removed ada"), steps)
            assertEquals(emptySet(), noted())
        }

    @Test
    fun signingInAgainKeepsTheNewLoginFromTheOldRemoval() =
        runTest {
            val draft = JmapAccountDraft("https://mail.example.org/.well-known/jmap", "ada@example.org", "secret")
            logins.remove(login.id)
            val full = TestLifecycle(onRemoved = { error("disk full") })
            val repository = process(full)
            val first = assertIs<ConnectOutcome.Connected>(repository.connect(draft)).account
            assertFailsWith<IllegalStateException> { repository.remove(first.id) }

            assertIs<ConnectOutcome.Connected>(repository.connect(draft))
            process(recording).finishRemovals()

            assertEquals(listOf(first.id), logins.logins().map { it.id })
            assertTrue(steps.isEmpty())
        }

    @Test
    fun anAccountWhoseRemovalIsBeingFinishedIsNotListed() =
        runTest {
            notes.write(mapOf(login.id to ""))
            val reached = CompletableDeferred<Unit>()
            val go = CompletableDeferred<Unit>()
            val slow =
                TestLifecycle(
                    onRemoving = {
                        reached.complete(Unit)
                        go.await()
                    },
                )
            val repository = process(slow)

            val finishing = launch { repository.finishRemovals() }
            reached.await()

            assertEquals(emptyList(), repository.savedAccounts())
            go.complete(Unit)
            finishing.join()
        }

    @Test
    fun aRemovalThatFailsAgainLeavesTheAccountListed() =
        runTest {
            notes.write(mapOf(login.id to ""))
            val repository = process(TestLifecycle(onRemoving = { error("cache locked") }))

            repository.finishRemovals()

            assertEquals(listOf(login.id), repository.savedAccounts().map { it.id })
            assertEquals(emptySet(), noted())
        }
}
