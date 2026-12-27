package com.otusfoss.core.accounts.presentation

import com.otusfoss.core.accounts.data.LoginOfferedAccounts
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.accounts.presentation.components.ConnectDraft
import com.otusfoss.core.jmap.login.JmapLogin
import com.otusfoss.core.jmap.login.LoginOffers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** What Core does with the accounts the other app offers, over a repository that has Ada's account, "a". */
@OptIn(ExperimentalCoroutinesApi::class)
class OfferedAccountsTest {
    private val ada = JmapLogin("a", "https://example.org/jmap", "ada", "Ada")
    private val grace = ada.copy(id = "b", username = "grace", trustedOrigins = setOf("https://api.example.org"))
    private val offeredAda = OfferedAccount(ada.id, ada.sessionUrl, ada.username, ada.name)
    private val offeredGrace = OfferedAccount(grace.id, grace.sessionUrl, grace.username, grace.name)
    private val repository = AccountStateRepository()
    private val picture = CompletableDeferred<ByteArray?>()

    @Test
    fun theOtherAppIsAskedOnlyOnceAPageWantsItsAccounts() =
        runTest {
            val state = AccountsState(repository, this, offered = offers(ada, grace))
            runCurrent()
            assertEquals(emptyList(), state.offers.accounts)
            picture.complete(null)
            state.offers.load()
            assertEquals(listOf("grace"), state.offers.accounts.map { it.username })
        }

    @Test
    fun anAccountShowsBeforeItsPicture() =
        runTest {
            val state = AccountsState(repository, this, offered = offers(grace))
            val loading = launch { state.offers.load() }
            runCurrent()
            assertEquals(listOf(offeredGrace), state.offers.accounts)
            assertNull(state.offers.picture(offeredGrace))
            picture.complete(byteArrayOf(1))
            loading.join()
            assertContentEquals(byteArrayOf(1), state.offers.picture(offeredGrace))
        }

    @Test
    fun aCopyCarriesThePasswordAndTheHostsTheUserApproved() =
        runTest {
            val state = AccountsState(repository, this, offered = offers(grace))
            state.offers.connect(listOf(offeredGrace))
            runCurrent()
            val draft = repository.drafts.single()
            assertEquals("secret of b", draft.password)
            assertEquals(grace.trustedOrigins, draft.trustedOrigins)
            assertEquals(ConnectStatus.Connected("Ada"), state.status)
        }

    @Test
    fun withoutThePasswordNothingIsTried() =
        runTest {
            val state = AccountsState(repository, this, offered = offers(grace) { null })
            state.offers.connect(listOf(offeredGrace))
            runCurrent()
            assertEquals(ConnectStatus.Idle, state.status)
            assertEquals(emptyList(), repository.drafts)
        }

    @Test
    fun leavingWhileTheOtherAppAnswersConnectsNothing() =
        runTest {
            val answer = CompletableDeferred<String?>()
            val state = AccountsState(repository, this, offered = offers(grace) { answer.await() })
            state.offers.connect(listOf(offeredGrace))
            runCurrent()
            state.cancelConnect()
            answer.complete("secret")
            runCurrent()
            assertEquals(ConnectStatus.Idle, state.status)
            assertEquals(emptyList(), repository.drafts)
        }

    @Test
    fun oneThatFailsDoesNotKeepTheRestFromConnecting() =
        runTest {
            val state =
                AccountsState(repository, this, offered = offers(ada, grace) { id -> "secret".takeIf { id == "b" } })
            val unfinished = mutableListOf<OfferedAccount>()
            state.offers.connect(listOf(offeredAda, offeredGrace), unfinished::add)
            runCurrent()
            assertEquals(listOf("grace"), repository.drafts.map { it.username })
            assertEquals(listOf(offeredAda), unfinished)
            assertEquals(ConnectStatus.Idle, state.status)
        }

    @Test
    fun severalAccountsReportTheirChangeOnce() =
        runTest {
            var changes = 0
            val state = AccountsState(repository, this, offered = offers(ada, grace)) { changes++ }
            state.offers.connect(listOf(offeredAda, offeredGrace))
            runCurrent()
            assertEquals(listOf("ada", "grace"), repository.drafts.map { it.username })
            assertEquals(1, changes)
        }

    @Test
    fun trustingAHostAnswersTheQuestionThatWasAsked() =
        runTest {
            val state = AccountsState(repository, this, offered = offers(ada, grace))
            repository.answers += ConnectOutcome.ConfirmHost("one.example", "https://one.example")
            repository.answers += ConnectOutcome.ConfirmHost("two.example", "https://two.example")
            state.offers.connect(listOf(offeredAda, offeredGrace))
            runCurrent()
            assertEquals(ConnectStatus.ConfirmHost("one.example"), state.status)
            state.trustHost()
            runCurrent()
            val retried = repository.drafts.last()
            assertEquals("ada", retried.username)
            assertEquals(setOf("https://one.example"), retried.trustedOrigins)
        }

    @Test
    fun aFailedCopyFillsInTheServerWithItsWholePath() {
        val draft = ConnectDraft()
        draft.fill(offeredAda.copy(sessionUrl = "https://mail.example.org/tenant/.well-known/jmap"))
        assertEquals("https://mail.example.org/tenant/.well-known/jmap", draft.sessionUrl)
        draft.fill(offeredAda.copy(sessionUrl = "https://mail.example.org/.well-known/jmap"))
        assertEquals("mail.example.org", draft.server)
    }

    private fun offers(
        vararg logins: JmapLogin,
        answer: suspend (String) -> String? = { "secret of $it" },
    ) = LoginOfferedAccounts(Offers(logins.toList(), picture, answer))

    private class Offers(
        private val offered: List<JmapLogin>,
        private val picture: CompletableDeferred<ByteArray?>,
        private val answer: suspend (String) -> String?,
    ) : LoginOffers {
        override suspend fun logins() = offered

        override suspend fun password(id: String) = answer(id)

        override suspend fun picture(id: String) = picture.await()
    }
}
