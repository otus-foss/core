package com.otusfoss.core.accounts.presentation

import com.otusfoss.core.accounts.data.LoginOfferedAccounts
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.jmap.login.JmapLogin
import com.otusfoss.core.jmap.login.LoginOffers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** What Core does with the accounts the other app offers, over a repository that has Ada's account, "a". */
@OptIn(ExperimentalCoroutinesApi::class)
class OfferedAccountsTest {
    private val ada = JmapLogin("a", "https://example.org/jmap", "ada", "Ada")
    private val grace = ada.copy(id = "b", username = "grace", trustedOrigins = setOf("https://api.example.org"))
    private val offeredGrace = OfferedAccount(grace.id, grace.sessionUrl, grace.username, grace.name)
    private val repository = AccountStateRepository()

    @Test
    fun theOtherAppIsAskedOnlyOnceAPageWantsItsAccounts() =
        runTest {
            val state = AccountsState(repository, this, offers(ada, grace))
            runCurrent()
            assertEquals(emptyList(), state.offers.accounts)
            state.offers.load()
            assertEquals(listOf("grace"), state.offers.accounts.map { it.username })
        }

    @Test
    fun aCopyCarriesThePasswordAndTheHostsTheUserApproved() =
        runTest {
            val state = AccountsState(repository, this, offers(grace))
            state.offers.connect(offeredGrace)
            runCurrent()
            val draft = repository.drafts.single()
            assertEquals("secret of b", draft.password)
            assertEquals(grace.trustedOrigins, draft.trustedOrigins)
            assertEquals(ConnectStatus.Connected("Ada"), state.status)
        }

    @Test
    fun withoutThePasswordNothingIsTried() =
        runTest {
            val state = AccountsState(repository, this, offers(grace) { null })
            state.offers.connect(offeredGrace)
            runCurrent()
            assertEquals(ConnectStatus.Idle, state.status)
            assertEquals(emptyList(), repository.drafts)
        }

    @Test
    fun leavingWhileTheOtherAppAnswersConnectsNothing() =
        runTest {
            val answer = CompletableDeferred<String?>()
            val state = AccountsState(repository, this, offers(grace) { answer.await() })
            state.offers.connect(offeredGrace)
            runCurrent()
            state.cancelConnect()
            answer.complete("secret")
            runCurrent()
            assertEquals(ConnectStatus.Idle, state.status)
            assertEquals(emptyList(), repository.drafts)
        }

    private fun offers(
        vararg logins: JmapLogin,
        answer: suspend (String) -> String? = { "secret of $it" },
    ) = LoginOfferedAccounts(Offers(logins.toList(), answer))

    private class Offers(
        private val offered: List<JmapLogin>,
        private val answer: suspend (String) -> String?,
    ) : LoginOffers {
        override suspend fun logins() = offered

        override suspend fun password(id: String) = answer(id)
    }
}
