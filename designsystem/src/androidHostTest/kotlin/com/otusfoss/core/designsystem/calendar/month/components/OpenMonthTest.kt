package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import com.otusfoss.core.designsystem.calendar.month.DESIGN_PHONE
import com.otusfoss.core.designsystem.calendar.month.ScheduleDays
import com.otusfoss.core.designsystem.calendar.month.SchedulePage
import com.otusfoss.core.designsystem.calendar.month.decemberDates
import com.otusfoss.core.designsystem.calendar.month.dragPanel
import com.otusfoss.core.designsystem.calendar.month.swipeSideways
import com.otusfoss.core.designsystem.calendar.month.tap
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.OtusTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A page that rests on its month opens it on the month's events, and closes it by a drag, a day, or back. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = DESIGN_PHONE)
class OpenMonthTest {
    @get:Rule
    val compose = createComposeRule()
    private val days = ScheduleDays(decemberDates()).apply { restsAt = DateStop.Month }
    private val back = DirectNavigationEventInput()

    private fun show() {
        compose.setContent {
            OtusTheme { WithBackDispatcher(back) { SchedulePage(days) } }
        }
        compose.waitForIdle()
    }

    private fun open() {
        compose.runOnIdle { days.room.show(DateStop.Events) }
        assertStop(DateStop.Events)
    }

    private fun assertStop(stop: DateStop) = compose.runOnIdle { assertEquals(stop, days.room.stop) }

    private fun lastWeek() = compose.onNodeWithContentDescription(LAST_WEEK).getUnclippedBoundsInRoot()

    @Test
    fun aDragOpensTheMonthAndClosesItAgain() {
        show()
        compose.dragPanel(MONTH_Y, 300f)
        assertStop(DateStop.Events)
        compose.runOnIdle { assertEquals(1f, days.room.named) }
        compose.dragPanel(OPEN_Y, -300f)
        assertStop(DateStop.Month)
        compose.runOnIdle { assertEquals(0f, days.room.named) }
    }

    @Test
    fun theMonthFollowsTheFingerBothWays() {
        show()
        val shares = mutableListOf<Float>()
        val record = { compose.runOnIdle { shares += days.room.named } }
        compose.onRoot().performTouchInput { down(Offset(MIDDLE_X, MONTH_Y)) }
        repeat(6) {
            compose.onRoot().performTouchInput { moveBy(Offset(0f, 40f)) }
            record()
        }
        assertEquals(shares.sorted(), shares)
        val far = shares.last()
        assertTrue(far in 0.2f..0.9f)

        repeat(3) { compose.onRoot().performTouchInput { moveBy(Offset(0f, -40f)) } }
        compose.runOnIdle { assertEquals(shares[2], days.room.named, A_TOUCH) }
        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()
        compose.runOnIdle { assertTrue(days.room.named == 0f || days.room.named == 1f) }
    }

    @Test
    fun theWholeCellOfAnOpenDayPicksItAndClosesTheMonth() {
        show()
        open()
        compose.onNodeWithContentDescription(LAST_WEEK).assertHeightIsAtLeast(100.dp)
        val cell = lastWeek()
        compose.onRoot().performTouchInput {
            down(Offset((cell.left + cell.right).value / 2, cell.bottom.value - 8f))
            up()
        }
        compose.waitForIdle()
        assertStop(DateStop.Month)
        assertEquals(LocalDate(2026, 12, 28), days.selected.start)
    }

    @Test
    fun theKeyboardOpensAndClosesTheMonthOnItsName() {
        compose.setContent {
            OtusTheme {
                WithBackDispatcher(back) {
                    SchedulePage(days, pill = { MonthPill(days.month, onPrevious = {}, onNext = {}, room = it) })
                }
            }
        }
        compose.waitForIdle()
        val name = compose.onNodeWithContentDescription("December 2026")
        name.requestFocus()

        name.performKeyInput { pressKey(Key.Enter) }
        compose.waitForIdle()
        assertStop(DateStop.Events)

        name.performKeyInput { pressKey(Key.Spacebar) }
        compose.waitForIdle()
        assertStop(DateStop.Month)
    }

    @Test
    fun aResizedWindowLaysTheOpenMonthOutAgain() {
        var height by mutableStateOf(TALL)
        compose.setContent {
            val window =
                object : WindowInfo {
                    override val isWindowFocused = true
                    override val containerSize = IntSize(WIDE, height)
                }
            CompositionLocalProvider(LocalWindowInfo provides window) {
                OtusTheme { Box(Modifier.size(WIDE.dp, height.dp)) { WithBackDispatcher(back) { SchedulePage(days) } } }
            }
        }
        compose.waitForIdle()
        open()

        height = SHORT
        compose.waitForIdle()

        assertStop(DateStop.Events)
        assertTrue(lastWeek().bottom <= SHORT.dp, "The last week ends at ${lastWeek().bottom}")
    }

    @Test
    fun backClosesTheOpenMonth() {
        show()
        open()
        compose.runOnIdle { back.backCompleted() }
        assertStop(DateStop.Month)
    }

    @Test
    fun theOpenMonthTurnsAndStaysOpen() {
        show()
        open()
        compose.swipeSideways(OPEN_Y, direction = -1f)
        assertEquals(YearMonth(2027, 1), days.month)
        assertStop(DateStop.Events)
        compose.runOnIdle { assertEquals(1f, days.room.named) }
        compose.swipeSideways(OPEN_Y, direction = 1f)
        assertEquals(YearMonth(2026, 12), days.month)
    }

    @Test
    fun aDayIsHeardWithItsEvents() {
        show()
        compose.tap("Friday, 25 December, PTO, Christmas lunch")
        assertEquals(LocalDate(2026, 12, 25), days.selected.start)
    }

    @Test
    fun anOpenMonthClosesWithoutAJumpAsThePageComesToRestOnTheWeek() {
        show()
        open()
        compose.mainClock.autoAdvance = false

        compose.runOnUiThread { days.restsAt = DateStop.Week }

        val steps =
            List(A_MOVE) {
                compose.mainClock.advanceTimeByFrame()
                days.room.named + days.room.position
            }
        assertTrue(steps.zipWithNext().all { (from, to) -> abs(to - from) < A_LEAP }, steps.toString())
        compose.mainClock.autoAdvance = true
        assertStop(DateStop.Week)
        compose.runOnIdle { assertFalse(days.room.expansion.expanded) }
    }

    private companion object {
        const val LAST_WEEK = "Monday, 28 December, PTO, Ski weekend with the Webers, proposed"

        const val MIDDLE_X = 206f

        /** Inside the resting month, and inside the open one. */
        const val MONTH_Y = 200f
        const val OPEN_Y = 600f
        const val A_TOUCH = 0.02f

        /** Frames that outlast the room's change of rest, and more than one of them moves the room by. */
        const val A_MOVE = 60
        const val A_LEAP = 0.4f

        /** A window inside the phone's screen, before and after it is made shorter. */
        const val WIDE = 412
        const val TALL = 900
        const val SHORT = 620
    }
}
