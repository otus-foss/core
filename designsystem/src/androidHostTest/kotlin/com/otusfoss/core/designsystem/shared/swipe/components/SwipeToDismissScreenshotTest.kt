package com.otusfoss.core.designsystem.shared.swipe.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SwipeToDismissScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun atRest() = compose.screenshot("swipe_to_dismiss_rest") { Toast() }

    // Short of the threshold the end behind is dim; past it, "Dismiss" brightens.
    @Test
    fun short() = compose.screenshot("swipe_to_dismiss_short", { drag(-100f) }) { Toast() }

    @Test
    fun armed() = compose.screenshot("swipe_to_dismiss_armed", { drag(180f) }) { Toast() }

    /** Holds the finger down after dragging the toast by [distance] pixels, so it never settles. */
    private fun ComposeContentTestRule.drag(distance: Float) {
        mainClock.autoAdvance = false
        onNodeWithTag(TOAST).performTouchInput {
            down(center)
            repeat(STEPS) { moveBy(Offset(distance / STEPS, 0f)) }
        }
        mainClock.advanceTimeBy(SETTLE_MILLIS)
    }

    @Composable
    private fun Toast() =
        Box(Modifier.width(344.dp).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            SwipeToDismiss({}, Modifier.width(180.dp).testTag(TOAST)) {
                Box(
                    Modifier.fillMaxWidth().height(48.dp).background(OtusColors.bgLight, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text("Message archived") }
            }
        }

    private companion object {
        const val TOAST = "toast"
        const val STEPS = 10
        const val SETTLE_MILLIS = 200L
    }
}
