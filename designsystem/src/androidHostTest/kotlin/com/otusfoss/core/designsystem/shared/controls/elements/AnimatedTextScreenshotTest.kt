package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AnimatedTextScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun settled() = compose.screenshot("animated_text_settled") { AnimatedText("October 2026", order = 10) }
}
