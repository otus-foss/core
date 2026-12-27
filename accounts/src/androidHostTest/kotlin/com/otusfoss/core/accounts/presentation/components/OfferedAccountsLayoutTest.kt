package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.accounts.domain.OfferedAccounts
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.DemoAccounts
import com.otusfoss.core.accounts.presentation.DemoAccounts.mail
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** Where the accounts of the other app go, and what stays of the pick among them. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w390dp-h600dp")
class OfferedAccountsLayoutTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun manyAccountsLeaveTheFormInReach() {
        val state = offering(9)
        show(state) {
            Column { ConnectStep(state, mail, "Mail", { AVATAR }, providersSheet = {}, onNext = {}) }
        }

        compose.onNodeWithContentDescription("Server").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun anUntickedAccountStaysSoWhenTheCardLeavesThePageAndComesBack() {
        val state = offering(2)
        var shown by mutableStateOf(true)
        show(state) {
            val draft = rememberConnectDraft()
            if (shown) Column { OfferedAccountsAction(draft, state, "Mail") { AVATAR } }
        }
        compose.onNodeWithText("Person 1").performClick()

        shown = false
        compose.waitForIdle()
        shown = true

        compose.onNodeWithText("Person 1").assertIsOff()
        compose.onNodeWithText("Connect 1 Mail account").assertIsDisplayed()
    }

    @Test
    fun accountsThatReadTheSameSayWhichServerTheyAreOn() {
        val twins =
            listOf("mail.example.org", "mail.example.net").map {
                OfferedAccount(it, "https://$it/.well-known/jmap", "ruby", "Ruby Stein")
            }
        val state = DemoAccounts.state(offered = Offered(twins + person(3)))
        show(state) {
            val draft = rememberConnectDraft()
            Column { OfferedAccountsAction(draft, state, "Mail") { AVATAR } }
        }

        compose.onNodeWithText("mail.example.org").assertExists()
        compose.onNodeWithText("mail.example.net").assertExists()
        compose.onNodeWithText("example.org").assertDoesNotExist()
    }

    private fun offering(count: Int) = DemoAccounts.state(offered = Offered(List(count, ::person)))

    private fun person(number: Int) =
        OfferedAccount("$number", "https://example.org/jmap", "person$number", "Person $number")

    private fun show(
        state: AccountsState,
        content: @Composable () -> Unit,
    ) {
        compose.setContent {
            val back = rememberNavigationEventDispatcherOwner(parent = null)
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides back) {
                LaunchedEffect(Unit) { state.offers.load() }
                OtusTheme(content = content)
            }
        }
    }

    private class Offered(
        private val all: List<OfferedAccount>,
    ) : OfferedAccounts {
        override suspend fun accounts() = all

        override suspend fun draft(id: String): JmapAccountDraft? = null

        override suspend fun picture(id: String): ByteArray? = null
    }

    private companion object {
        val AVATAR = ChipAvatar("P", 0)
    }
}
