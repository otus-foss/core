package com.otusfoss.core.designsystem.calendar.events.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.HoldMenu
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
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
    fun holdingARowOffersItsActionsAndDoesNotOpenIt() {
        val calls = mutableListOf<String>()
        compose.setContent {
            OtusTheme {
                HoldMenu(listOf(UiAction("Delete") { calls += "deleted" })) { onHold ->
                    val open = { calls += "opened" }
                    EventRow("Client call", "11:15", "Work", FolderColor.Blue, open, onLongClick = onHold)
                }
            }
        }
        compose.onNodeWithText("Client call").performTouchInput { longClick() }
        compose.onNodeWithText("Delete").performClick()
        assertEquals(listOf("deleted"), calls)
    }

    @Composable
    private fun Day(
        textScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
    ) = OnPage(textScale = textScale, direction = direction) {
        EventGroup(day) { event, neighbors ->
            EventRow(
                event.title,
                event.start,
                "Work",
                event.color,
                onClick = {},
                end = event.end,
                place = event.place,
                proposed = event.proposed,
                neighbors = neighbors,
            )
        }
    }
}
