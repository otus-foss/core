package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class CountBadgeScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** A single digit in a circle, and longer counts stretching it into a pill. */
    @Test
    fun counts() =
        compose.screenshot("count_badge") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CountBadge("3")
                CountBadge("42")
                CountBadge("99+")
            }
        }
}
