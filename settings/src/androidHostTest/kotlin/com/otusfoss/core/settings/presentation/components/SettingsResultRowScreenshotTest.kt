package com.otusfoss.core.settings.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.settings.presentation.DemoSettings
import com.otusfoss.core.settings.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** Search results: a page with a chevron, settings with their values, and one that waits on another. */
@RunWith(RobolectricTestRunner::class)
class SettingsResultRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun results() =
        compose.screenshot("settings_result_rows") {
            val shown = listOf("Notifications", "New mail", "Mail sound", "Swipe left", "Text size")
            Column { DemoSettings.index.filter { it.title in shown }.forEach { SettingsResultRow(it) } }
        }
}
