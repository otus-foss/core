package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import com.otusfoss.core.designsystem.shared.people.elements.Avatar
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.shared.rows.components.RowSelection
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class MailStackTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun lowerEdgeOpensTheRowAndSelectionKeepsItsBounds() {
        val selected = mutableStateOf(false)
        val read = mutableStateOf(false)
        var opens = 0
        val thread =
            CompactRowText(
                first = RowLine("German terms review"),
                second = RowLine("Legal team"),
                trailing = "Oct 23",
                count = "4",
                countPlacement = CountPlacement.Stack,
                description = "German terms review, 4 messages",
            )
        compose.setContent {
            OtusTheme {
                CompactContentRow(
                    thread,
                    read = read.value,
                    taps = EntryTaps({ opens++ }),
                    selection = RowSelection(selected.value),
                ) { Avatar("LT", size = EntryTokens.avatarSize) }
            }
        }
        val row = compose.onNodeWithContentDescription(thread.description)
        val bounds = row.fetchSemanticsNode().boundsInRoot
        row.performTouchInput { click(Offset(center.x, height - 3f)) }
        compose.runOnIdle { assertEquals(1, opens) }
        compose.mainClock.autoAdvance = false
        listOf(read, selected).forEach { state ->
            listOf(4, 2, 20, 20).forEach { frames ->
                compose.runOnIdle { state.value = !state.value }
                repeat(frames) {
                    compose.mainClock.advanceTimeByFrame()
                    assertEquals(bounds, row.fetchSemanticsNode().boundsInRoot)
                }
            }
        }
    }
}
