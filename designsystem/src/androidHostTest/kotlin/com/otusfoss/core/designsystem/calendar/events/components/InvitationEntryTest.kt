package com.otusfoss.core.designsystem.calendar.events.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.rows.components.entryNeighbors
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class InvitationEntryTest {
    @get:Rule val compose = createComposeRule()

    private val invitations =
        listOf(
            "Print fair planning" to "Mara König, 10:30 to 11:00",
            "Exhibition walkthrough with the whole gallery team and the printers" to
                "Alexandra Schwarzenberger-Lindqvist, all day until Sat 17 Oct",
        )

    @Test
    fun picture() = compose.screenshot("invitation_entries") { Entries() }

    @Test
    fun largeTextPicture() = compose.screenshot("invitation_entries_large_text") { Entries(textScale = 2f) }

    @Test
    fun aTapAndAHoldAreSeparate() {
        val calls = mutableListOf<String>()
        compose.setContent {
            OtusTheme {
                InvitationEntry(
                    "Print fair planning",
                    "Mara König",
                    "Fri 16 Oct",
                    ChipAvatar("MK", 0),
                    onClick = { calls += "opened" },
                    onLongClick = { calls += "held" },
                )
            }
        }

        compose.onNodeWithText("Print fair planning").performClick().performTouchInput { longClick() }

        assertEquals(listOf("opened", "held"), calls)
    }

    @Composable
    private fun Entries(textScale: Float = 1f) =
        OnPage(textScale = textScale) {
            invitations.forEachIndexed { index, (title, line) ->
                InvitationEntry(
                    title,
                    line,
                    "Fri 16 Oct",
                    ChipAvatar("MK", index),
                    onClick = {},
                    neighbors = entryNeighbors(index, invitations.size),
                )
            }
        }
}
