package com.otusfoss.core.accounts.presentation.components

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.presentation.DemoAccounts
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AddressAvatarsTest {
    @get:Rule
    val compose = createComposeRule()

    private val edited = mutableListOf<String>()

    @Test
    fun accountsWithoutAddressesHaveNoAvatarsToChange() {
        show(DemoAccounts.jdoe)
        compose.onAllNodes(hasClickAction()).assertCountEquals(0)
    }

    @Test
    fun aSingleAddressHasNoRowForEveryAddress() {
        show(DemoAccounts.grace)
        compose.onAllNodes(hasClickAction()).assertCountEquals(1)
    }

    @Test
    fun theFirstRowChangesEveryAddressAndTheOthersTheirOwn() {
        show(DemoAccounts.grace, DemoAccounts.ada)
        compose.onNodeWithText("Change the avatar of every address").performClick()
        compose.onNodeWithText("countess@example.org").performClick()
        assertEquals(listOf("every", "ada countess@example.org"), edited)
    }

    private fun show(vararg accounts: ConnectedAccount) =
        compose.setContent {
            AddressAvatars(
                accounts.toList(),
                DemoAccounts.avatars,
                note = null,
                onEdit = { account, email -> edited += "$account $email" },
                onEditEvery = { edited += "every" },
            )
        }
}
