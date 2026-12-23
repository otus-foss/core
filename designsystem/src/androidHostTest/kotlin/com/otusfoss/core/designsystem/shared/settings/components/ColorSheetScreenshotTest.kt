package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ColorSheetScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun withReset() =
        compose.screenScreenshot("color_sheet") {
            ColorSheet("Accent", Color(0xFF5A7EA4), onPick = {}, onDismiss = {}, onReset = {})
        }
}
