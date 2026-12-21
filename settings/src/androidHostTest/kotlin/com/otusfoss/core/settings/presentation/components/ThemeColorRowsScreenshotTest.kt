package com.otusfoss.core.settings.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.settings.presentation.DemoSettings
import com.otusfoss.core.settings.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ThemeColorRowsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun builtInFolded() =
        compose.screenshot("theme_color_rows_folded") { Column { ThemeColorRows(ThemeChoice(), false, {}, {}) } }

    /** Every color unfolded is taller than the phone, so this one runs on a taller screen. */
    @Test
    @Config(qualifiers = "w360dp-h1600dp-xhdpi")
    fun customUnfolded() =
        compose.screenshot("theme_color_rows_custom") { Column { ThemeColorRows(DemoSettings.custom, true, {}, {}) } }
}
