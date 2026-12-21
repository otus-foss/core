package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import com.otusfoss.core.designsystem.screenshot.drawnWindow
import com.otusfoss.core.designsystem.screenshot.pngBytes
import java.io.File

/**
 * Saves the window to `build/reports/toasts/[name].png`, where a motion's steps can be compared by
 * eye. A paused clock never finishes the redraw `captureToImage` waits for, so this draws the
 * window itself.
 */
internal fun AndroidComposeTestRule<*, out ComponentActivity>.captureWindow(name: String) {
    val directory = File("build/reports/toasts").apply { mkdirs() }
    File(directory, "$name.png").writeBytes(runOnUiThread { drawnWindow() }.pngBytes())
}
