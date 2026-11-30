package com.otusfoss.core.designsystem.shared.feedback.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ToastScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** Text alone, an action with its timer ring, and a long text that grows the toast. */
    @Test
    fun variants() =
        compose.screenshot("toast") {
            Column(Modifier.width(344.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Toast("Draft saved", action = null, remaining = null)
                Toast("Moved to Archive", UiAction("Undo") {}, remaining = 0.6f)
                Toast(
                    "Could not send to grace@example.org. The server said the mailbox is full; try again later.",
                    UiAction("Retry") {},
                    remaining = null,
                )
            }
        }

    /** Being dragged, a shade lighter. */
    @Test
    fun lifted() =
        compose.screenshot("toast_lifted") {
            Toast("Moved to Archive", UiAction("Undo") {}, remaining = 0.6f, Modifier.width(344.dp), lifted = true)
        }
}
