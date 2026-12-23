package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetRowInset
import com.otusfoss.core.designsystem.shared.settings.components.SettingRow
import com.otusfoss.core.designsystem.shared.settings.components.SettingToggleRow
import com.otusfoss.core.designsystem.shared.settings.elements.ValueButton
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SheetFrameScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun header() =
        compose.screenScreenshot("sheet_frame_header") {
            SheetFrame(
                "Send later",
                onDismiss = {},
                done = UiAction("Schedule", onClick = {}),
            ) { Text("Tomorrow at 8:00", Modifier.padding(SheetTokens.inset), color = OtusColors.text2) }
        }

    // On a sheet, value buttons and fields take a lighter fill than on a page.
    @Test
    fun controls() = compose.screenScreenshot("sheet_frame_controls") { Controls() }

    @Test
    fun controlsLight() =
        compose.screenScreenshot("sheet_frame_controls_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            Controls()
        }

    @Composable
    private fun Controls() =
        SheetFrame("New calendar", onDismiss = {}, done = UiAction("Create", enabled = false, onClick = {})) {
            InputField("Name", "", {}, Modifier.sheetInset(), placeholder = "Gallery")
            Column(Modifier.sheetRowInset()) {
                SettingRow("Account", {}) { ValueButton("Work") }
                SettingToggleRow("Show in lists", checked = false, {})
            }
        }

    @Test
    fun headerActions() =
        compose.screenshot("sheet_header_action") {
            Row(horizontalArrangement = Arrangement.spacedBy(SheetTokens.gap)) {
                SheetHeaderAction("Clear", {})
                SheetHeaderAction("Done", {}, enabled = false)
                SheetHeaderAction("Reset", {}, color = OtusColors.text2)
            }
        }
}
