package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_mark_email_unread
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.folders.elements.FolderGlyph
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class RaisedChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun states() = compose.screenshot("filter_chip_states") { Chips() }

    @Test
    fun light() = compose.screenshot("filter_chip_light", palette = ThemeChoice(ThemeBase.Light).palette) { Chips() }

    @Test
    fun badge() =
        compose.screenshot("badged_symbol") {
            IconButton("Open filters", {}, badgeCount = 3) { Symbol(Res.drawable.symbol_mark_email_unread) }
        }
}

@Composable
private fun Chips() {
    Column {
        Chip("Unread", {}, selected = true) {
            Symbol(Res.drawable.symbol_mark_email_unread, size = ControlTokens.chipIconSize)
        }
        Chip("Last 7 days", {}, role = ChipRole.Radio)
        Chip(ChipLabel("Invoices", "Finance"), {
        }, selected = true) {
            FolderGlyph(
                FolderColor.Yellow,
                size = ControlTokens.chipIconSize,
            )
        }
        Chip("All folders…", {}, role = ChipRole.Button) {
            FolderGlyph(FolderColor.Default, size = ControlTokens.chipIconSize)
        }
    }
}
