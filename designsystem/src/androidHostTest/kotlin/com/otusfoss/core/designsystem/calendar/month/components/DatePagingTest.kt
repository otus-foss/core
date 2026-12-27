package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import com.otusfoss.core.designsystem.calendar.month.DESIGN_PHONE
import com.otusfoss.core.designsystem.calendar.month.HEADER_Y
import com.otusfoss.core.designsystem.calendar.month.OCTOBER
import com.otusfoss.core.designsystem.calendar.month.STRIP_Y
import com.otusfoss.core.designsystem.calendar.month.ScheduleDays
import com.otusfoss.core.designsystem.calendar.month.SchedulePage
import com.otusfoss.core.designsystem.calendar.month.TODAY
import com.otusfoss.core.designsystem.calendar.month.sampleDates
import com.otusfoss.core.designsystem.calendar.month.swipeSideways
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.shared.sidebar.components.Sidebar
import com.otusfoss.core.designsystem.shared.sidebar.components.SidebarState
import com.otusfoss.core.designsystem.shared.sidebar.components.SidebarSwipeArea
import com.otusfoss.core.designsystem.theme.OtusTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import androidx.compose.ui.semantics.SemanticsActions.CustomActions as PageTurns

/** Turning pages with a swipe or a screen reader, and the sidebar's swipe beside it. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = DESIGN_PHONE)
class DatePagingTest {
    @get:Rule
    val compose = createComposeRule()
    private val days = ScheduleDays(sampleDates())
    private val sidebar = SidebarState()

    private fun show() {
        compose.setContent { OtusTheme { WithBackDispatcher { Page() } } }
        compose.waitForIdle()
    }

    @Composable
    private fun Page() {
        SidebarSwipeArea(sidebar) { SchedulePage(days, Modifier.fillMaxSize()) }
        Sidebar(sidebar, title = "Calendars", header = {}) {}
    }

    private fun day(day: Int) = LocalDate(2026, 10, day)

    @Test
    fun aSwipeOnTheStripMovesTheSelectionByAWeek() {
        show()
        compose.swipeSideways(STRIP_Y, direction = -1f)
        assertEquals(day(21)..day(21), days.selected)
        compose.swipeSideways(STRIP_Y, direction = 1f)
        compose.swipeSideways(STRIP_Y, direction = 1f)
        assertEquals(day(7)..day(7), days.selected)
    }

    @Test
    fun aCancelledSwipeTurnsNothing() {
        show()
        compose.onRoot().performTouchInput {
            down(Offset(centerX + 150f, STRIP_Y))
            repeat(5) { moveBy(Offset(-60f, 0f)) }
            cancel()
        }
        compose.waitForIdle()

        assertEquals(TODAY..TODAY, days.selected)
    }

    @Test
    fun aWeekIntoAnotherMonthShowsThatMonth() {
        days.select(day(28)..day(28))
        show()
        compose.swipeSideways(STRIP_Y, direction = -1f)
        assertEquals(LocalDate(2026, 11, 4), days.selected.start)
        assertEquals(YearMonth(2026, 11), days.month)
    }

    @Test
    fun aSwipeOnTheOpenMonthTurnsTheMonthAndLeavesTheSelection() {
        show()
        compose.runOnIdle { days.room.show(DateStop.Month) }
        compose.swipeSideways(STRIP_Y, direction = -1f)
        assertEquals(YearMonth(2026, 11), days.month)
        assertEquals(TODAY..TODAY, days.selected)
    }

    @Test
    fun aSwipeOnTheYearTurnsTheYear() {
        show()
        compose.runOnIdle { days.room.show(DateStop.Year) }
        compose.swipeSideways(STRIP_Y, direction = 1f)
        assertEquals(YearMonth(2025, 10), days.month)
        assertEquals(TODAY..TODAY, days.selected)
    }

    @Test
    fun closingTheMonthGoesBackToTheSelectedDaysMonth() {
        show()
        compose.runOnIdle { days.room.show(DateStop.Month) }
        compose.swipeSideways(STRIP_Y, direction = -1f)
        compose.runOnIdle { days.room.show(DateStop.Week) }
        compose.runOnIdle { assertEquals(OCTOBER, days.month) }
    }

    @Test
    fun aSwipeOnTheStripLeavesTheSidebarShut() {
        show()
        compose.swipeSideways(STRIP_Y, direction = 1f)
        assertFalse(sidebar.isOpen)
        assertEquals(0f, sidebar.progress)
    }

    @Test
    fun aSwipeOnTheHeaderStillOpensTheSidebar() {
        show()
        compose.swipeSideways(HEADER_Y, direction = 1f)
        assertTrue(sidebar.isOpen)
        assertEquals(TODAY..TODAY, days.selected)
    }

    @Test
    fun aScreenReaderTurnsThePageWithItsOwnActions() {
        show()
        turn("Next week")
        assertEquals(day(21), days.selected.start)
        turn("Previous week")
        assertEquals(TODAY, days.selected.start)
    }

    private fun turn(label: String) {
        val node =
            compose.onNodeWithContentDescription(
                "Wednesday, ${days.selected.start.day} October",
                substring = true,
            )
        val actions = node.fetchSemanticsNode().config[PageTurns]
        compose.runOnIdle { actions.first { it.label == label }.action() }
        compose.waitForIdle()
    }
}
