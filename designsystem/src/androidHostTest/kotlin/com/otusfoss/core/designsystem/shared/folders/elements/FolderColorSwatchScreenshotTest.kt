package com.otusfoss.core.designsystem.shared.folders.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** Every folder color, Default as an empty ring; the tints differ between dark and light themes. */
@RunWith(RobolectricTestRunner::class)
class FolderColorSwatchScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun everyColor() = compose.screenshot("folder_color_swatch") { Swatches() }

    @Test
    fun everyColorLight() =
        compose.screenshot("folder_color_swatch_light", palette = ThemeChoice(ThemeBase.Light).palette) { Swatches() }

    @Composable
    private fun Swatches() =
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) { FolderColor.entries.forEach { FolderColorSwatch(it) } }
}
