package com.otusfoss.core.designsystem.shared.selection.components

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
class PickerSearchScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun empty() =
        compose.screenshot("picker_search_empty") { PickerSearch("", {}, "Search folders", Modifier.width(320.dp)) }

    @Test
    fun withText() =
        compose.screenshot("picker_search_text") {
            PickerSearch("rece", {}, "Search folders", Modifier.width(320.dp))
        }
}
