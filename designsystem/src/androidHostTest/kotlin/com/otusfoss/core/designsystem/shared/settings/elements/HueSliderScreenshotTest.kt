package com.otusfoss.core.designsystem.shared.settings.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class HueSliderScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // The default track, then a pale and a dark one that preview the colors a choice gives.
    @Test
    fun tracks() =
        compose.screenshot("hue_slider") {
            Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                HueSlider(210f, {}, "Hue")
                HueSlider(0f, {}, "Hue", saturation = 0.3f, lightness = 0.8f)
                HueSlider(MAX_HUE, {}, "Hue", saturation = 0.9f, lightness = 0.25f)
            }
        }
}
