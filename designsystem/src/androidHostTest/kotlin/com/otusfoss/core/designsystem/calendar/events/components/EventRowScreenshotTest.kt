package com.otusfoss.core.designsystem.calendar.events.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.HeldRow
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class EventRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private class Sample(
        val title: String,
        val start: String,
        val end: String? = null,
        val place: String? = null,
        val color: FolderColor = FolderColor.Blue,
        val proposed: Boolean = false,
        val declined: Boolean = false,
    )

    private val day =
        listOf(
            Sample("Print week", "All day", place = "Studio 3", color = FolderColor.Teal),
            Sample("Coffee with Eli", "08:30", "09:00", "Café Lumen", FolderColor.Orange),
            Sample("Client call", "11:15", "11:55"),
            Sample(
                "Exhibition walkthrough with the whole gallery team and the printers",
                "14:00",
                "15:30",
                "West Gallery, Room 2, second floor behind the long white wall",
                FolderColor.Teal,
            ),
            Sample("Portfolio review", "16:00", "16:45", "Studio 3", proposed = true),
            Sample("Pottery class", "18:00", "19:30", "Studio 3", FolderColor.Teal, declined = true),
        )

    @Test
    fun aDayOfEvents() = compose.screenshot("event_rows") { Day() }

    @Test
    fun aDayOfEventsLight() =
        compose.screenshot("event_rows_light", palette = ThemeChoice(ThemeBase.Light).palette) { Day() }

    @Test
    fun aDayOfEventsOnBlack() =
        compose.screenshot("event_rows_black", palette = ThemeChoice(ThemeBase.Black).palette) { Day() }

    @Test
    fun rowsGrowWithLargeText() = compose.screenshot("event_rows_large_text") { Day(textScale = 2f) }

    @Test
    fun rowsMirrorRightToLeft() =
        compose.screenshot("event_rows_right_to_left") { Day(direction = LayoutDirection.Rtl) }

    @Test
    fun aRowSaysItsCalendarAndThatItIsProposed() {
        var opened = 0
        compose.setContent {
            OtusTheme {
                EventRow("Portfolio review", "16:00", "Work", FolderColor.Blue, { opened++ }, proposed = true)
            }
        }
        compose.onNodeWithContentDescription("Work calendar, proposed", substring = true).assertExists()
        compose.onNodeWithText("Portfolio review").assertHasClickAction().performClick()
        assertEquals(1, opened)
    }

    @Test
    fun aRowSaysThatItIsDeclined() {
        compose.setContent {
            OtusTheme { EventRow("Pottery class", "18:00", "Work", FolderColor.Teal, {}, declined = true) }
        }
        compose.onNodeWithContentDescription("Work calendar, declined", substring = true).assertExists()
    }

    @Test
    fun holdingARowLiftsItWithItsActionsAndDoesNotOpenIt() {
        val calls = show("Delete")
        row(onPage = true).performTouchInput { longClick() }
        compose.onAllNodesWithText(TITLE).assertCountEquals(2)
        // The menu takes no tap until it has stood still for a moment.
        compose.mainClock.advanceTimeBy(SETTLED)
        compose.onNodeWithText("Delete").performClick()
        assertEquals(listOf("Delete"), calls)
        compose.onAllNodesWithText(TITLE).assertCountEquals(1)
    }

    @Test
    fun aTapOnTheLiftedRowOpensItOnce() {
        val calls = show("Delete")
        row(onPage = true).performTouchInput { longClick() }
        row(onPage = false).performClick()
        assertEquals(listOf("opened"), calls)
    }

    @Test
    fun aLiftedRowStaysWhereItWas() {
        show("Delete")
        val before = row(onPage = true).getUnclippedBoundsInRoot()
        row(onPage = true).performTouchInput { longClick() }
        assertEquals(before, row(onPage = false).getUnclippedBoundsInRoot())
    }

    @Test
    fun aRowWithoutActionsDoesNotLift() {
        show()
        compose.onNodeWithText(TITLE).performTouchInput { longClick() }
        compose.onAllNodesWithText(TITLE).assertCountEquals(1)
    }

    private fun row(onPage: Boolean) =
        compose.onNode(hasText(TITLE) and hasAnyAncestor(isDialog()).let { if (onPage) !it else it })

    /** One row with [actions], and what it is asked to do. */
    private fun show(vararg actions: String): List<String> {
        val calls = mutableListOf<String>()
        val open: () -> Unit = { calls += "opened" }
        compose.setContent {
            OtusTheme {
                Box(Modifier.fillMaxSize().padding(horizontal = PageTokens.pageInset)) {
                    val offered = actions.map { UiAction(it) { calls += it } }
                    HeldRow(TITLE, TITLE, offered, open, Modifier.padding(top = 100.dp)) { onHold ->
                        EventRow(TITLE, "11:15", "Work", FolderColor.Blue, open, onLongClick = onHold)
                    }
                }
            }
        }
        return calls
    }

    @Composable
    private fun Day(
        textScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
    ) = OnPage(textScale = textScale, direction = direction) {
        Column {
            day.forEach { event ->
                EventRow(
                    event.title,
                    event.start,
                    "Work",
                    event.color,
                    onClick = {},
                    end = event.end,
                    place = event.place,
                    proposed = event.proposed,
                    declined = event.declined,
                )
            }
        }
    }

    private companion object {
        const val TITLE = "Client call"
        const val SETTLED = 1000L
    }
}
