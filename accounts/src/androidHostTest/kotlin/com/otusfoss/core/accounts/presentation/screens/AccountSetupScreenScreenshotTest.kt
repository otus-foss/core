package com.otusfoss.core.accounts.presentation.screens

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.DemoAccounts
import com.otusfoss.core.accounts.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.feedback.components.InfoText
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The accounts page while it loads, empty, with accounts, and with its sheet and dialog open. */
@RunWith(RobolectricTestRunner::class)
class AccountSetupScreenScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun loading() = shot("account_setup_loading", DemoAccounts.state(loads = false))

    @Test
    fun noAccounts() = shot("account_setup_empty", DemoAccounts.state())

    @Test
    fun accounts() = shot("account_setup_accounts", withAccounts())

    @Test
    fun storageError() = shot("account_setup_storage_error", DemoAccounts.state(storageFails = true))

    @Test
    fun connectSheet() =
        shot("account_setup_connect_sheet", withAccounts()) {
            onNode(hasText("Connect an account") and hasClickAction()).performClick()
        }

    @Test
    fun removeDialog() =
        shot("account_setup_remove_dialog", withAccounts()) {
            onNodeWithContentDescription("Remove Grace").performClick()
        }

    @Test
    fun removeDialogWithUnsentMail() =
        shot(
            "account_setup_remove_dialog_unsent",
            withAccounts(),
            "2 unsent messages will be lost.",
        ) {
            onNodeWithContentDescription("Remove Grace").performClick()
        }

    private fun withAccounts() = DemoAccounts.state(listOf(DemoAccounts.ada, DemoAccounts.grace))

    private fun shot(
        name: String,
        state: AccountsState,
        removalLoss: String? = null,
        act: ComposeContentTestRule.() -> Unit = {},
    ) = compose.screenScreenshot(name, act) {
        AccountSetupScreen(
            state,
            DemoAccounts.avatars,
            avatarEditor = { _, _, _ -> },
            title = "Accounts",
            service = DemoAccounts.mail,
            onBack = {},
            avatarsInfo = InfoText("Address avatars", "Where the app shows them."),
            removalLoss = { removalLoss },
        )
    }
}
