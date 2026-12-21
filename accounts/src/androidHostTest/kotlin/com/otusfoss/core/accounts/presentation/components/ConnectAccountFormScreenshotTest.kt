package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.DemoAccounts
import com.otusfoss.core.accounts.presentation.DemoAccounts.mail
import com.otusfoss.core.accounts.screenshot.screenshot
import com.otusfoss.core.accounts.screenshot.waitForServerCheck
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The sign-in form empty, filled in, and after each way a sign-in can end. */
@RunWith(RobolectricTestRunner::class)
class ConnectAccountFormScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun empty() {
        val state = DemoAccounts.state()
        compose.screenshot("connect_account_form_empty") { Column { ConnectAccountForm(state, mail) } }
    }

    @Test
    fun filledIn() = shot("connect_account_form_filled", DemoAccounts.state())

    @Test
    fun invalidUsername() =
        shot(
            "connect_account_form_invalid_username",
            DemoAccounts.state(),
            ConnectDraft("mail.example.org", "ada:work"),
        )

    @Test
    fun connecting() = shot("connect_account_form_connecting", DemoAccounts.signedIn(null))

    @Test
    fun failed() = shot("connect_account_form_failed", DemoAccounts.signedIn(DemoAccounts.wrongPassword))

    @Test
    fun confirmHost() =
        shot(
            "connect_account_form_confirm_host",
            DemoAccounts.signedIn(ConnectOutcome.ConfirmHost("auth.example.net", "https://auth.example.net")),
        )

    @Test
    fun connected() {
        val account = ConnectedAccount("ada", "Ada Lovelace", "ada@example.org", "mail.example.org")
        shot("connect_account_form_connected", DemoAccounts.signedIn(ConnectOutcome.Connected(account)))
    }

    /** The fields of [draft], filled in by default, and the Connect button, as [state] leaves them. */
    private fun shot(
        name: String,
        state: AccountsState,
        draft: ConnectDraft = ConnectDraft("mail.example.org", "ada@example.org").apply { password = "secret" },
    ) = compose.screenshot(name, act = { waitForServerCheck() }) {
        Column {
            ConnectAccountFields(draft, state, mail)
            ConnectButton(draft, state)
        }
    }
}
