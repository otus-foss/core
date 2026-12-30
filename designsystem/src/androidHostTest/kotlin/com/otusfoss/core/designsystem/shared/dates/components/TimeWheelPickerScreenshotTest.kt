package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import kotlinx.datetime.LocalTime
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class TimeWheelPickerScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun wholeDay() =
        compose.screenScreenshot("time_wheel_picker") {
            WithBackDispatcher {
                TimeWheelPicker("Send at", LocalTime(9, 30), LocalTime(0, 0)..LocalTime(23, 59), "Schedule", {}, {})
            }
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
}
