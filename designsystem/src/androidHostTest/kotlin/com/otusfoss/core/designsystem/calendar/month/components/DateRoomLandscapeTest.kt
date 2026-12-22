package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.toSize
import com.otusfoss.core.designsystem.calendar.month.ScheduleDays
import com.otusfoss.core.designsystem.calendar.month.SchedulePage
import com.otusfoss.core.designsystem.calendar.month.dragPanel
import com.otusfoss.core.designsystem.calendar.month.sampleDates
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A window too short for the month and the year scrolls them rather than squeeze them. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h360dp-mdpi")
class DateRoomLandscapeTest {
    @get:Rule
    val compose = createComposeRule()
    private val days = ScheduleDays(sampleDates())

    private fun show(stop: DateStop) {
        compose.setContent { OtusTheme { WithBackDispatcher { SchedulePage(days) } } }
        compose.runOnIdle { days.room.show(stop) }
        compose.waitForIdle()
    }

    /** Where [name] is laid out, also the part of it that is scrolled out of sight. */
    private fun bounds(name: String): Rect {
        val node = compose.onNodeWithContentDescription(name).fetchSemanticsNode()
        return Rect(node.positionInRoot, node.size.toSize())
    }

    private fun assertStop(stop: DateStop) = compose.runOnIdle { assertEquals(stop, days.room.stop) }

    @Test
    fun theMonthsLastWeekIsReachedByScrolling() {
        show(DateStop.Month)
        compose.onNodeWithContentDescription(LAST_DAY).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun aDragScrollsTheMonthAndThenClosesThePanel() {
        show(DateStop.Month)
        val top = bounds(FIRST_DAY).top
        compose.dragPanel(ROWS_Y, -SHORT_DRAG)
        assertStop(DateStop.Month)
        assertTrue(bounds(FIRST_DAY).top < top, "The month did not scroll")
        compose.dragPanel(ROWS_Y, -LONG_DRAG)
        assertStop(DateStop.Week)
    }

    @Test
    fun aDragDownFromTheMonthStillReachesTheYear() {
        show(DateStop.Month)
        compose.dragPanel(ROWS_Y, SHORT_DRAG)
        assertStop(DateStop.Year)
    }

    @Test
    fun theYearsDaysStayLegibleAndItsMonthsApart() {
        show(DateStop.Year)
        val january = bounds("January 2026")
        assertTrue(january.height >= DateRoomTokens.miniDayMinHeight.value * DateRoomTokens.MONTH_ROWS)
        assertTrue(january.bottom <= bounds("April 2026").top + 1f, "The rows of months overlap")
        compose.onNodeWithContentDescription("December 2026").performScrollTo().assertIsDisplayed()
    }

    private companion object {
        const val FIRST_DAY = "Monday, 28 September"
        const val LAST_DAY = "Sunday, 1 November"

        /** Inside the open month's rows. */
        const val ROWS_Y = 150f
        const val SHORT_DRAG = 80f
        const val LONG_DRAG = 260f
    }
}
