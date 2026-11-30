package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_pets
import com.otusfoss.core.designsystem.resources.symbol_star
import com.otusfoss.core.designsystem.resources.symbol_work
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SymbolSwatchScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun oneSelected() = compose.screenshot("symbol_swatch") { Swatches() }

    @Test
    fun oneSelectedLight() =
        compose.screenshot("symbol_swatch_light", palette = ThemeChoice(ThemeBase.Light).palette) { Swatches() }

    @Composable
    private fun Swatches() =
        Row {
            SymbolSwatch(Res.drawable.symbol_star, "Star", selected = true, {})
            SymbolSwatch(Res.drawable.symbol_pets, "Paw", selected = false, {})
            SymbolSwatch(Res.drawable.symbol_work, "Briefcase", selected = false, {})
        }
}
