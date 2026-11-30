package com.otusfoss.core.settings.presentation.screens

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.settings.presentation.DemoSettings
import com.otusfoss.core.settings.presentation.ThemeSettingsState
import com.otusfoss.core.settings.screenshot.screenScreenshot
import com.otusfoss.core.storage.inMemoryChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The theme page on the default theme, on a light one, and on a custom theme with its colors unfolded. */
@RunWith(RobolectricTestRunner::class)
class ThemeSettingsScreenScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun otus() = shot("theme_settings", ThemeChoice())

    @Test
    fun light() = shot("theme_settings_light", ThemeChoice(ThemeBase.Light))

    @Test
    fun custom() =
        shot("theme_settings_custom", DemoSettings.custom) { onNodeWithText("Customize colors").performScrollTo() }

    private fun shot(
        name: String,
        choice: ThemeChoice,
        act: ComposeContentTestRule.() -> Unit = {},
    ) {
        val state = ThemeSettingsState(inMemoryChoice()).apply { select(choice) }
        compose.screenScreenshot(name, act, state.palette) { ThemeSettingsScreen(state, onBack = {}) }
    }
}
