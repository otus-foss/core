package com.otusfoss.core.designsystem.shared.settings.elements

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SwatchStackScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun several() =
        compose.screenshot("swatch_stack") {
            SwatchStack(listOf(OtusColors.accentLight, OtusColors.accentRegular, Color(0xFFF2994A), OtusColors.bgDark))
        }

    @Test
    fun single() = compose.screenshot("swatch_stack_single") { SwatchStack(listOf(OtusColors.accentRegular)) }
}
