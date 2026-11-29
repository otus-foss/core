package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ToggleSwitchScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun off() = compose.screenshot("toggle_switch_off") { ToggleSwitch(checked = false) }

    @Test
    fun on() = compose.screenshot("toggle_switch_on") { ToggleSwitch(checked = true) }
}
