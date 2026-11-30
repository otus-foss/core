package com.otusfoss.core.designsystem.shared.filters.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class FilterShowBarScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun enabled() = compose.screenshot("filter_show_bar") { FilterShowBar("Show 24", {}, {}) }

    /** Nothing to show and nothing to reset: both greyed out. */
    @Test
    fun disabled() =
        compose.screenshot("filter_show_bar_disabled") {
            FilterShowBar("Show 0", {}, {}, applyEnabled = false, resetEnabled = false)
        }
}
