package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.components.ButtonPair
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class DialogFrameScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun frameWithField() =
        compose.screenScreenshot("dialog_frame") {
            DialogFrame(
                "Rename folder",
                onDismiss = {},
                buttons = { ButtonPair(UiAction("Cancel", onClick = {}), UiAction("Rename", onClick = {})) },
            ) { InputField("Name", "Receipts 2026", {}) }
        }

    @Test
    fun panel() =
        compose.screenshot("dialog_panel") {
            DialogPanel(Modifier.width(300.dp), SmoothCornerShape(16.dp)) {
                Text("Storage")
                Text("Mail on this phone takes 412 MB.", color = OtusColors.text2)
            }
        }

    // A long title at a large text size leaves little room: the warning scrolls, and the buttons stay.
    @Test
    @Config(qualifiers = "w640dp-h320dp-land-xhdpi")
    fun aWarningThatDoesNotFitCanBeScrolledToAboveTheButtons() {
        val warning = "Past ones go too. You can't undo this."
        val title =
            "Delete every \"Quarterly budget planning and hiring discussion with department heads and project " +
                "leads for the coming financial year\"?"
        compose.setContent {
            OtusTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                    ConfirmDialog(title, warning, "Delete", {}, {})
                }
            }
        }
        compose.onNodeWithText(warning).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Delete").assertIsDisplayed()
    }
}
