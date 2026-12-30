package com.otusfoss.core.designsystem.mail.subscriptions.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SubscriptionEntryTest {
    @get:Rule
    val compose = createComposeRule()

    /** A screen reader hears a row's description and none of its text. */
    @Test
    fun theDescriptionNamesTheNewsletterAndSaysWhenItWasLeft() {
        var status by mutableStateOf(SubscriptionStatus.Subscribed)
        compose.setContent {
            SubscriptionEntry(
                SubscriptionText("Hopper Gazette", "Oct 31", "Last email Oct 31, Ada account"),
                ChipAvatar("H", 0),
                status,
                onOpen = {},
                onUnsubscribe = {},
            )
        }
        val row = compose.onNode(hasText("Hopper Gazette"))
        row.assertContentDescriptionEquals("Hopper Gazette, Last email Oct 31, Ada account")
        compose.onNodeWithContentDescription("Unsubscribe from Hopper Gazette").assertExists()

        status = SubscriptionStatus.Unsubscribed
        row.assertContentDescriptionEquals("Hopper Gazette, Last email Oct 31, Ada account, Unsubscribed")
    }
}
