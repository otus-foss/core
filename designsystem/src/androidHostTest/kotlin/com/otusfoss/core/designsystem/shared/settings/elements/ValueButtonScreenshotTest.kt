package com.otusfoss.core.designsystem.shared.settings.elements

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ValueButtonScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun plain() = compose.screenshot("value_button_plain") { ValueButton("Every 15 minutes") }

    @Test
    fun swatch() = compose.screenshot("value_button_swatch") { ValueButton("Blue", swatch = OtusColors.accentRegular) }

    @Test
    fun longValue() =
        compose.screenshot("value_button_long_value") {
            ValueButton("ada.lovelace@analytical-engine.example.com", swatch = OtusColors.accentLight)
        }
}
