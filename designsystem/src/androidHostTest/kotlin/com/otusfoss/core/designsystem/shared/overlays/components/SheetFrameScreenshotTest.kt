package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_send
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SheetFrameScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // With a close button the title starts the header and Done becomes the primary button below.
    @Test
    fun closeButton() =
        compose.screenScreenshot("sheet_frame_close_button") {
            SheetFrame(
                "Send later",
                onDismiss = {},
                done = UiAction("Schedule", Res.drawable.symbol_send, onClick = {}),
                closeButton = true,
            ) { Text("Tomorrow at 8:00", Modifier.padding(SheetTokens.inset), color = OtusColors.text2) }
        }

    @Test
    fun headerActions() =
        compose.screenshot("sheet_header_action") {
            Row(horizontalArrangement = Arrangement.spacedBy(SheetTokens.gap)) {
                SheetHeaderAction("Clear", {})
                SheetHeaderAction("Done", {}, enabled = false)
                SheetHeaderAction("Reset", {}, color = OtusColors.accentLight)
            }
        }
}
