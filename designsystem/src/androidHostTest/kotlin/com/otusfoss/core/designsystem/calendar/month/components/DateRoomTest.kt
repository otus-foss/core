package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.navigationevent.DirectNavigationEventInput
import com.otusfoss.core.designsystem.calendar.month.DESIGN_PHONE
import com.otusfoss.core.designsystem.calendar.month.OCTOBER
import com.otusfoss.core.designsystem.calendar.month.STRIP_Y
import com.otusfoss.core.designsystem.calendar.month.ScheduleDays
import com.otusfoss.core.designsystem.calendar.month.SchedulePage
import com.otusfoss.core.designsystem.calendar.month.TODAY
import com.otusfoss.core.designsystem.calendar.month.dragPanel
import com.otusfoss.core.designsystem.calendar.month.sampleDates
import com.otusfoss.core.designsystem.calendar.month.tap
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.OtusTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/** The room's three stops: reached by the pill and by dragging, left by a tapped day or by back. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = DESIGN_PHONE)
class DateRoomTest {
    @get:Rule
    val compose = createComposeRule()
    private val days = ScheduleDays(sampleDates())
    private val back = DirectNavigationEventInput()

    private fun show() {
        compose.setContent {
            OtusTheme {
                WithBackDispatcher(back) { SchedulePage(days) }
            }
        }
        compose.waitForIdle()
    }

    private fun assertStop(stop: DateStop) = compose.runOnIdle { assertEquals(stop, days.room.stop) }

    @Test
    fun thePillGoesFromWeekToMonthToYearAndBack() {
        show()
        compose.tap("October 2026")
        assertStop(DateStop.Month)
        compose.tap("October 2026")
        assertStop(DateStop.Year)
        compose.tap("2026")
        assertStop(DateStop.Week)
    }

    @Test
    fun aDragOpensOneStopAfterTheOtherAndClosesAgain() {
        show()
        compose.dragPanel(STRIP_Y, 200f)
        assertStop(DateStop.Month)
        compose.dragPanel(MONTH_Y, 400f)
        assertStop(DateStop.Year)
        compose.dragPanel(YEAR_Y, -400f)
        assertStop(DateStop.Month)
        compose.dragPanel(MONTH_Y + 100f, -220f)
        assertStop(DateStop.Week)
    }

    @Test
    fun aTappedDayIsSelectedAndClosesThePanel() {
        show()
        compose.runOnIdle { days.room.show(DateStop.Month) }
        compose.tap("Wednesday, 21 October, 2 calendars with events")
        assertStop(DateStop.Week)
        assertEquals(LocalDate(2026, 10, 21)..LocalDate(2026, 10, 21), days.selected)
    }

    @Test
    fun aTappedDayOfAnotherMonthShowsThatMonth() {
        show()
        compose.runOnIdle { days.room.show(DateStop.Month) }
        compose.tap("Monday, 28 September")
        assertEquals(YearMonth(2026, 9), days.month)
        assertEquals(LocalDate(2026, 9, 28), days.selected.start)
    }

    @Test
    fun theMonthStaysWhileItsTappedWeekCloses() {
        show()
        compose.runOnIdle { days.room.show(DateStop.Month) }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithContentDescription("Sunday, 1 November").performClick()
        compose.mainClock.advanceTimeBy(HALF_A_CLOSE)
        assertEquals(OCTOBER, days.month)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(YearMonth(2026, 11), days.month)
    }

    @Test
    fun threeSelectedDaysStayThree() {
        days.select(TODAY..LocalDate(2026, 10, 16))
        show()
        compose.tap("Saturday, 17 October")
        assertEquals(LocalDate(2026, 10, 17)..LocalDate(2026, 10, 19), days.selected)
    }

    @Test
    fun aMonthTappedInTheYearOpens() {
        show()
        compose.runOnIdle { days.room.show(DateStop.Year) }
        compose.tap("March 2026")
        assertStop(DateStop.Month)
        assertEquals(YearMonth(2026, 3), days.month)
        assertEquals(TODAY, days.selected.start)
    }

    @Test
    fun backClosesAnOpenPanelAndGoesBackToTheSelectedMonth() {
        show()
        compose.runOnIdle { days.room.show(DateStop.Year) }
        compose.tap("March 2026")
        compose.runOnIdle { back.backCompleted() }
        assertStop(DateStop.Week)
        compose.runOnIdle { assertEquals(OCTOBER, days.month) }
    }

    @Test
    fun anOpenMonthHoldsStillAsThePageComesToRestOnIt() {
        show()
        compose.runOnIdle { days.room.show(DateStop.Month) }
        compose.waitForIdle()
        val open = lastWeek()
        compose.mainClock.autoAdvance = false

        compose.runOnUiThread { days.restsAt = DateStop.Month }

        repeat(A_MOVE) {
            compose.mainClock.advanceTimeByFrame()
            assertEquals(open.value, lastWeek().value, HALF_DP)
        }
    }

    @Test
    fun aMonthTheRoomRestsOnStaysOpenAfterATap() {
        days.restsAt = DateStop.Month
        show()
        assertStop(DateStop.Month)
        compose.tap("Wednesday, 21 October, 2 calendars with events")
        assertStop(DateStop.Month)
        assertEquals(LocalDate(2026, 10, 21), days.selected.start)
        compose.onNodeWithContentDescription(LAST_WEEK).assertIsDisplayed()
    }

    private fun lastWeek(): Dp = compose.onNodeWithContentDescription(LAST_WEEK).getUnclippedBoundsInRoot().top

    private companion object {
        const val LAST_WEEK = "Monday, 26 October"

        /** Frames that outlast the room's change of rest. */
        const val A_MOVE = 30
        const val HALF_DP = 0.5f

        /** Inside the open month, and inside the open year. */
        const val MONTH_Y = 200f
        const val YEAR_Y = 600f

        /** Long enough for the panel to move, too short for it to shut. */
        const val HALF_A_CLOSE = 80L
    }
}
