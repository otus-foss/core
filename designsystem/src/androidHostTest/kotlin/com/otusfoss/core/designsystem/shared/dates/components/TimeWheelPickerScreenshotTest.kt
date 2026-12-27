package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.OtusTheme
import kotlinx.datetime.LocalTime
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@RunWith(RobolectricTestRunner::class)
class TimeWheelPickerScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun wholeDay() =
        compose.screenScreenshot("time_wheel_picker") {
            WithBackDispatcher {
                TimeWheelPicker("Send at", LocalTime(9, 30), WHOLE_DAY, "Schedule", {}, {})
            }
        }

    @Test
    fun scheduleWhileTheHourSpinsTakesTheHourItShows() {
        var chosen: LocalTime? = null
        compose.setContent {
            OtusTheme {
                WithBackDispatcher {
                    TimeWheelPicker("Send at", LocalTime(9, 30), WHOLE_DAY, "Schedule", {}, { chosen = it })
                }
            }
        }
        compose.mainClock.autoAdvance = false
        compose.onNodeWithContentDescription("Hour choices").performTouchInput { swipeDown(durationMillis = 100) }
        compose.mainClock.advanceTimeBy(100)

        compose.onNodeWithText("Schedule").performClick()
        compose.mainClock.advanceTimeByFrame()
        val stopped = centeredHour()
        compose.mainClock.advanceTimeBy(5_000)

        assertNotEquals(9, stopped)
        assertEquals(LocalTime(stopped, 30), chosen)
    }

    private fun centeredHour(): Int {
        val wheel = compose.onNodeWithContentDescription("Hour choices").fetchSemanticsNode()
        return wheel.children
            .minBy { abs(it.boundsInRoot.center.y - wheel.boundsInRoot.center.y) }
            .config[SemanticsProperties.Text]
            .first()
            .text
            .toInt()
    }

    /** Later today: no time before 14:20 shows, and the start hour offers only its later minutes. */
    @Test
    fun laterToday() =
        compose.screenScreenshot("time_wheel_picker_later_today") {
            WithBackDispatcher {
                TimeWheelPicker("Send at", LocalTime(14, 0), LocalTime(14, 17)..LocalTime(23, 59), "Schedule", {}, {})
            }
        }

    /** A time between two steps shows its own minute between its neighbors. */
    @Test
    fun betweenSteps() =
        compose.screenScreenshot("time_wheel_picker_between_steps") {
            TimeWheelPicker("Send at", LocalTime(18, 23), LocalTime(0, 0)..LocalTime(23, 59), "Schedule", {}, {})
        }

    @Test
    fun theChosenTimeStaysWhenAnEarlierOnePasses() {
        var earliest by mutableStateOf(LocalTime(7, 55))
        var confirmed: LocalTime? = null
        compose.setContent {
            OtusTheme {
                WithBackDispatcher {
                    TimeWheelPicker("Time", LocalTime(8, 0), earliest..LocalTime(23, 59), "Set", {}) { confirmed = it }
                }
            }
        }
        compose.runOnIdle { earliest = LocalTime(8, 0) }
        compose.onNodeWithText("Set").performClick()
        compose.runOnIdle { assertEquals(LocalTime(8, 0), confirmed) }
    }

    private companion object {
        val WHOLE_DAY = LocalTime(0, 0)..LocalTime(23, 59)
    }
}
