package com.otusfoss.core.settings.presentation.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.settings.presentation.DemoSettings
import com.otusfoss.core.settings.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The theme cards of the theme page, with and without a custom theme, and the first-run picker. */
@RunWith(RobolectricTestRunner::class)
class ThemeCardsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun builtIn() = compose.screenshot("theme_cards") { ThemeCards(ThemeChoice(), {}) { emptyList() } }

    @Test
    fun customSelected() =
        compose.screenshot("theme_cards_custom") {
            val choice = DemoSettings.custom
            ThemeCards(choice, {}) { themeActions(it, choice, {}, {}) }
        }

    @Test
    fun picker() = compose.screenshot("theme_picker") { ThemePicker(ThemeChoice(ThemeBase.Light), {}) }

    @Test
    fun pickerInThreeColumns() =
        compose.screenshot("theme_picker_three_columns") { ThemePicker(DemoSettings.custom, {}, columns = 3) }
}
