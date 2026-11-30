package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.components.ButtonPair
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class DialogFrameScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun frameWithField() =
        compose.screenScreenshot("dialog_frame") {
            DialogFrame("Rename folder", onDismiss = {}) {
                InputField("Name", "Receipts 2026", {})
                ButtonPair(UiAction("Cancel", onClick = {}), UiAction("Rename", onClick = {}))
            }
        }

    @Test
    fun panel() =
        compose.screenshot("dialog_panel") {
            DialogPanel(Modifier.width(300.dp), SmoothCornerShape(16.dp)) {
                Text("Storage")
                Text("Mail on this phone takes 412 MB.", color = OtusColors.text2)
            }
        }
}
