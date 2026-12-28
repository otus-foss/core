package com.otusfoss.core.designsystem.shared.feedback.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class RefreshIndicatorScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** The arc grows to the threshold at 1, where the circle gets its full strength. */
    @Test
    fun pulling() =
        compose.screenshot("refresh_indicator_pulling") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.3f, 0.6f, 0.9f, 1f).forEach { RefreshIndicator({ it }, refreshing = false) }
            }
        }

    /** Tests stop infinite animations, so the spinner shows its first frame: a dot at the top. */
    @Test
    fun refreshing() =
        compose.screenshot("refresh_indicator_refreshing") {
            RefreshIndicator({ 1f }, refreshing = true)
        }

    /** With instant animations the arc stands still instead of turning. */
    @Test
    fun refreshingInstantly() =
        compose.screenshot("refresh_indicator_instant") {
            CompositionLocalProvider(LocalMotionScale provides Float.POSITIVE_INFINITY) {
                RefreshIndicator({ 1f }, refreshing = true)
            }
        }
}
