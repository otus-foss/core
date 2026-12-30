package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SheetSurfaceScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // The bare surface every sheet shares: scrim, rounded top, and only what the content draws.
    @Test
    fun bareSurface() = compose.screenScreenshot("sheet_surface") { BareSheet() }

    @Test
    fun blackSurfaceHasAnOutline() =
        compose.screenScreenshot("sheet_surface_black", palette = ThemeChoice(ThemeBase.Black).palette) { BareSheet() }

    @Test
    @Config(qualifiers = "w900dp-h600dp-xhdpi")
    fun blackSurfaceOnAWideScreen() =
        compose.screenScreenshot("sheet_surface_black_wide", palette = ThemeChoice(ThemeBase.Black).palette) {
            BareSheet()
        }

    @Composable
    private fun BareSheet() {
        SheetSurface("Storage", onDismiss = {}, onDone = {}) { close, _, _ ->
            SheetHandle(Modifier.align(Alignment.CenterHorizontally))
            Text("Mail on this phone takes 412 MB.", Modifier.padding(SheetTokens.inset))
            ActionButton("Close", close, Modifier.fillMaxWidth().padding(SheetTokens.inset))
        }
    }
}
