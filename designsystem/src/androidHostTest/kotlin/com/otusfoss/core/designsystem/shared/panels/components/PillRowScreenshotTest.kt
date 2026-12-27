package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_tune
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.Chip
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PillRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun fits() =
        compose.screenshot("pill_row") {
            PillRow(Modifier.width(340.dp)) {
                Chip("Unread", {}, selected = true)
                Chip("Files", {})
            }
        }

    // More pills than fit fade out at the end, before the filter button that stays put.
    @Test
    fun overflowsWithTrailing() =
        compose.screenshot("pill_row_overflow") {
            PillRow(
                Modifier.width(340.dp),
                trailing = {
                    IconButton(
                        "Filter",
                        {},
                        look = IconButtonLook.Bare,
                    ) { Symbol(Res.drawable.symbol_tune) }
                },
            ) {
                listOf("Unread", "Files", "Flagged", "Today", "From me").forEach { Chip(it, {}) }
            }
        }

    @Test
    fun overflowsRightToLeft() =
        compose.screenshot("pill_row_overflow_rtl") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                PillRow(Modifier.width(340.dp)) {
                    listOf("Unread", "Files", "Flagged", "Today", "From me").forEach { Chip(it, {}) }
                }
            }
        }
}
