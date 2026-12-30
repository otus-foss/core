package com.otusfoss.core.designsystem.shared.selection.elements

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class WheelPickerScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun middle() =
        compose.screenshot("wheel_picker_middle") {
            WheelPicker("Snooze", OPTIONS, 3, {}, Modifier.size(200.dp, 240.dp))
        }

    @Test
    fun first() =
        compose.screenshot("wheel_picker_first") {
            WheelPicker("Snooze", OPTIONS, 0, {}, Modifier.size(200.dp, 240.dp))
        }

    @Test
    fun longOption() =
        compose.screenshot("wheel_picker_long_option") {
            WheelPicker("Snooze", LONG, 1, {}, Modifier.size(160.dp, 240.dp))
        }

    @Test
    fun settledWheelKeepsSelection() {
        val chosen = mutableListOf<Int>()
        compose.setContent { WheelPicker("Snooze", OPTIONS, 3, { chosen += it }, Modifier.size(200.dp, 240.dp)) }
        compose.waitForIdle()
        assertEquals(listOf(3), chosen.distinct())
    }

    @Test
    fun loopingWheel() =
        compose.screenshot("wheel_picker_loops") {
            WheelPicker(
                "Minute",
                MINUTES,
                0,
                {},
                Modifier.size(200.dp, 250.dp),
                loops = true,
            )
        }

    @Test
    fun aLoopingWheelTurnsOnPastItsEnds() {
        var chosen by mutableIntStateOf(0)
        compose.setContent {
            WheelPicker("Minute", MINUTES, chosen, { chosen = it }, Modifier.size(200.dp, 250.dp), loops = true)
        }
        compose.onNodeWithText("55").performClick()
        compose.waitForIdle()
        assertEquals(MINUTES.lastIndex, chosen)

        compose.onNodeWithText("05").performClick()
        compose.waitForIdle()
        assertEquals(1, chosen)
    }

    // The caller sets a time the wheel does not show, as a new hour can do to the minutes.
    @Test
    fun aLoopingWheelFollowsItsCaller() {
        var chosen by mutableIntStateOf(1)
        compose.setContent {
            WheelPicker("Minute", MINUTES, chosen, { chosen = it }, Modifier.size(200.dp, 250.dp), loops = true)
        }
        compose.waitForIdle()

        compose.runOnIdle { chosen = MINUTES.lastIndex }
        compose.waitForIdle()

        assertEquals(MINUTES.lastIndex, chosen)
        compose.onNode(hasText("55") and isSelected()).assertIsDisplayed()
    }

    private companion object {
        val MINUTES = (0 until 60 step 5).map { it.toString().padStart(2, '0') }
        val OPTIONS = listOf("5 minutes", "15 minutes", "30 minutes", "1 hour", "3 hours", "Tomorrow", "Next week")
        val LONG = listOf("Later today", "Tomorrow morning at 8:00", "Next Monday")
    }
}
