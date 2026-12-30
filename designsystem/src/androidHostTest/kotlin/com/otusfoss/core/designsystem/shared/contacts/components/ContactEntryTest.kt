package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ContactEntryTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun anEntryWithoutTapsIsReadAsOneElementAndIsNoButton() {
        compose.setContent {
            OtusTheme {
                ContactEntry("Nina Rossi", "Pending", ChipAvatar("NR", colorIndex = 0), taps = null)
            }
        }

        compose.onNodeWithText("Nina Rossi").assertHasNoClickAction()
        compose.onNodeWithText("Pending").assertHasNoClickAction()
    }

    @Test
    fun anEntryWithTapsIsAButton() {
        compose.setContent {
            OtusTheme {
                ContactEntry("Nina Rossi", "Pending", ChipAvatar("NR", colorIndex = 0), EntryTaps({}))
            }
        }

        compose.onNodeWithText("Nina Rossi").assertHasClickAction()
    }
}
