package com.otusfoss.core.accounts.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.presentation.DemoAccounts
import com.otusfoss.core.accounts.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ConnectedAccountRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun severalAddresses() = compose.screenshot("connected_account_row_addresses") { Row(DemoAccounts.ada) }

    @Test
    fun oneAddress() = compose.screenshot("connected_account_row_one_address") { Row(DemoAccounts.grace) }

    @Test
    fun noAddress() = compose.screenshot("connected_account_row_no_address") { Row(DemoAccounts.jdoe) }

    @Composable
    private fun Row(account: ConnectedAccount) =
        ConnectedAccountRow(
            account,
            avatar = { DemoAccounts.avatars.avatar(account, it) },
            accountAvatar = DemoAccounts.avatars.accountAvatar(account),
            onRemove = {},
            onEditAvatar = {},
            onEditAll = {},
        )
}
