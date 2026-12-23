package com.otusfoss.core.designsystem.shared.filters.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.resources.symbol_edit
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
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

    @Test
    fun moreActions() = compose.screenshot("filter_show_bar_more") { BarWithMore() }

    /** Large text leaves the label less room than it needs, so it fades out. */
    @Test
    fun moreActionsWithLargeText() =
        compose.screenshot("filter_show_bar_more_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                BarWithMore()
            }
        }

    @Composable
    private fun BarWithMore() =
        FilterShowBar(
            "Show mails",
            {},
            {},
            more =
                listOf(
                    UiAction("Save view", Res.drawable.symbol_add) {},
                    UiAction("Edit view", Res.drawable.symbol_edit) {},
                ),
        )
}
