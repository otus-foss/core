package com.otusfoss.core.accounts.presentation

import com.otusfoss.core.accounts.data.SignInSetup
import com.otusfoss.core.accounts.data.fastmail
import com.otusfoss.core.accounts.domain.BrowserReturn
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.testing.SIGN_IN_SESSION_URL
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class ProviderSignInStateTest {
    private val setup = SignInSetup(declared = listOfNotNull(fastmail("https://app.example.org/client.json")))
    private val scope = CoroutineScope(Dispatchers.Unconfined)
    private val state = AccountsState(setup.accounts, scope, setup.signIns)
    private val provider = state.providers.single()

    @AfterTest
    fun stop() = scope.cancel()

    /** Storage runs on its own threads, so a status arrives a moment later. */
    private suspend fun awaitStatus(expected: ConnectStatus) =
        withTimeout(5.seconds) { while (state.status != expected) yield() }

    private suspend fun open() {
        val before = setup.browser.pages.size
        state.signIn(provider)
        withTimeout(5.seconds) { while (setup.browser.pages.size == before) yield() }
    }

    private fun redirect(answer: String) =
        BrowserReturn.Redirected(setup.browser.redirect(answer, issuer = "https://api.fastmail.com"))

    @Test
    fun aRedirectConnectsTheAccountAndTheResumeAfterItChangesNothing() =
        runBlocking {
            open()
            assertEquals(ConnectStatus.WaitingForBrowser, state.status)
            setup.browser.returnWith(redirect("code=${setup.server.code}"))
            setup.browser.returnWith(BrowserReturn.Resumed)
            awaitStatus(ConnectStatus.Connected("ada@example.org"))
        }

    @Test
    fun comingBackWithoutAnAnswerOffersAnotherTryAndTheFirstStillCounts() =
        runBlocking {
            open()
            setup.browser.returnWith(BrowserReturn.Resumed)
            awaitStatus(ConnectStatus.Failed(ConnectFailure.SignInUnfinished))
            assertEquals(provider, state.provider)
            setup.browser.returnWith(redirect("code=${setup.server.code}"))
            awaitStatus(ConnectStatus.Connected("ada@example.org"))
        }

    @Test
    fun tryingAgainReplacesTheFirstSignIn() =
        runBlocking {
            open()
            val first = redirect("error=access_denied")
            setup.browser.returnWith(BrowserReturn.Resumed)
            awaitStatus(ConnectStatus.Failed(ConnectFailure.SignInUnfinished))
            open()
            setup.browser.returnWith(first)
            awaitStatus(ConnectStatus.Failed(ConnectFailure.SignInExpired))
            setup.browser.returnWith(redirect("code=${setup.server.code}"))
            awaitStatus(ConnectStatus.Connected("ada@example.org"))
        }

    @Test
    fun whatComesBackBeforeTheNewPageOpensDoesNotEndTheNewSignIn() =
        runBlocking {
            open()
            val first = redirect("code=${setup.server.code}")
            setup.browser.returnWith(BrowserReturn.Resumed)
            awaitStatus(ConnectStatus.Failed(ConnectFailure.SignInUnfinished))

            val registering = CompletableDeferred<Unit>()
            val registered = CompletableDeferred<Unit>()
            setup.server.onRegister = {
                registering.complete(Unit)
                registered.await()
            }
            val server = assertNotNull(setup.signIns.offeredBy(SIGN_IN_SESSION_URL))
            state.signIn(server)
            withTimeout(5.seconds) { registering.await() }
            setup.browser.returnWith(BrowserReturn.Resumed)
            setup.browser.returnWith(first)
            assertEquals(ConnectStatus.WaitingForBrowser, state.status)

            registered.complete(Unit)
            withTimeout(5.seconds) { while (setup.browser.pages.size == 1) yield() }
            assertEquals(0, setup.server.exchanges.size)
            // The page opened a moment before its sign-in counts as waiting.
            yield()
            setup.browser.returnWith(BrowserReturn.Redirected(setup.browser.redirect("code=${setup.server.code}")))
            awaitStatus(ConnectStatus.Connected("ada@example.org"))
        }

    @Test
    fun aPasswordCanBeUsedWhileTheBrowserIsOpen() =
        runBlocking {
            open()
            state.connect(JmapAccountDraft(SIGN_IN_SESSION_URL, "ada", "wrong"))
            awaitStatus(ConnectStatus.Failed(ConnectFailure.WrongCredentials))
            assertNull(state.provider)
            withTimeout(5.seconds) {
                while (setup.store.read().isNotEmpty()) yield()
            }
        }

    @Test
    fun closingTheSheetForgetsTheSignIn() =
        runBlocking {
            open()
            state.cancelConnect()
            assertEquals(ConnectStatus.Idle, state.status)
            withTimeout(5.seconds) { while (setup.store.read().isNotEmpty()) yield() }
        }
}
