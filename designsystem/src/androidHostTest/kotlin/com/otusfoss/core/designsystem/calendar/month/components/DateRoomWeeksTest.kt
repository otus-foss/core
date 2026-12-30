package com.otusfoss.core.designsystem.calendar.month.components

import android.graphics.Bitmap
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import com.otusfoss.core.designsystem.calendar.month.DESIGN_PHONE
import com.otusfoss.core.designsystem.calendar.month.OCTOBER
import com.otusfoss.core.designsystem.calendar.month.ScheduleDays
import com.otusfoss.core.designsystem.calendar.month.SchedulePage
import com.otusfoss.core.designsystem.calendar.month.sampleDates
import com.otusfoss.core.designsystem.calendar.month.swipeSideways
import com.otusfoss.core.designsystem.screenshot.drawnWindow
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.OtusTheme
import kotlinx.datetime.YearMonth
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** A swipe to a month with another number of weeks moves the panel's edge, never the rows above it. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = DESIGN_PHONE)
class DateRoomWeeksTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theRowsHoldStillWhenTheMonthGainsAWeek() = assertRowsHold(OCTOBER, FIRST_OF_OCTOBERS_GRID)

    @Test
    fun theRowsHoldStillWhenTheMonthLosesAWeek() = assertRowsHold(NOVEMBER, FIRST_OF_NOVEMBERS_GRID)

    /** Swipes on from [month], whose first row starts on [firstDay], and compares the rows frame by frame. */
    private fun assertRowsHold(
        month: YearMonth,
        firstDay: String,
    ) {
        // No dots and no fill, so every month has its text on the same lines.
        val days = ScheduleDays(sampleDates(events = emptyList()).copy(showsSelection = false))
        compose.setContent { OtusTheme { WithBackDispatcher { SchedulePage(days) } } }
        compose.runOnIdle { days.room.show(DateStop.Month) }
        // A shut room goes back to the selected month, so another one is shown once it is open.
        compose.runOnIdle { days.month = month }
        compose.waitForIdle()
        val top =
            compose
                .onNodeWithContentDescription(firstDay)
                .fetchSemanticsNode()
                .boundsInRoot.top
                .toInt()
        val height = compose.runOnIdle { days.room.expansion.height }
        val rows = textLines(top)
        compose.mainClock.autoAdvance = false
        compose.swipeSideways(SWIPE_Y, -1f)
        repeat(FRAMES) { frame ->
            val now = textLines(top)
            assertTrue(rows.isNear(now), "Frame $frame: the rows moved from $rows to $now")
            compose.mainClock.advanceTimeByFrame()
        }
        assertEquals(month.plusMonth(), days.month)
        assertNotEquals(height, days.room.expansion.height, "The month kept its number of weeks")
    }

    /** The runs of lines that hold text, from the weekday letters down to the fifth week from [top]. */
    private fun textLines(top: Int): List<IntRange> {
        val window = compose.runOnUiThread { compose.drawnWindow() }
        val lines = (top - LETTERS_ABOVE..top + FIVE_WEEKS).filter(window::hasText)
        return lines.fold(emptyList()) { runs, line ->
            val last = runs.lastOrNull()
            val joins = last != null && line == last.last + 1
            if (joins) runs.dropLast(1).plusElement(last.first..line) else runs.plusElement(line..line)
        }
    }

    private fun List<IntRange>.isNear(other: List<IntRange>): Boolean =
        size == other.size && zip(other).all { (a, b) -> abs(a.first - b.first) <= 1 && abs(a.last - b.last) <= 1 }

    private companion object {
        val NOVEMBER = YearMonth(2026, 11)
        const val FIRST_OF_OCTOBERS_GRID = "Monday, 28 September"
        const val FIRST_OF_NOVEMBERS_GRID = "Monday, 26 October"

        /** Inside the open month's rows. */
        const val SWIPE_Y = 200f

        /** Long enough for the page to slide in and the panel to reach its new height. */
        const val FRAMES = 30

        /** From the first row's fill up to the weekday letters, and down past the fifth row's numbers. */
        const val LETTERS_ABOVE = 22
        const val FIVE_WEEKS = 248
    }
}

private fun YearMonth.plusMonth(): YearMonth = YearMonth(year, month.ordinal + 2)

/** Whether any pixel of the line at [y] stands out from the panel behind it. */
private fun Bitmap.hasText(y: Int): Boolean {
    val behind = getPixel(1, y)
    return (1 until width - 1).any { x -> getPixel(x, y).differsFrom(behind) }
}

private fun Int.differsFrom(other: Int): Boolean =
    abs(Color.red(this) - Color.red(other)) + abs(Color.green(this) - Color.green(other)) > TEXT_CONTRAST

private const val TEXT_CONTRAST = 40
