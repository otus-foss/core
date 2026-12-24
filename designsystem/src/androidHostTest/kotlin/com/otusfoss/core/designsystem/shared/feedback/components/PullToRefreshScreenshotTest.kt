package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.settings.components.SettingRow
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PullToRefreshScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun atRest() = compose.screenshot("pull_to_refresh_rest") { Inbox(refreshing = false) }

    /** Held short of the threshold, the rows leave room for the circle. */
    @Test
    fun pulling() =
        compose.screenshot(
            "pull_to_refresh_pulling",
            {
                onNodeWithText("Lunch on Friday?").performTouchInput {
                    down(center)
                    repeat(STEPS) { moveBy(Offset(0f, PULL / STEPS)) }
                }
                mainClock.advanceTimeByFrame()
            },
        ) { Inbox(refreshing = false) }

    @Test
    fun refreshing() =
        compose.screenshot(
            "pull_to_refresh_refreshing",
            { mainClock.advanceTimeBy(SPIN_MILLIS) },
        ) { Inbox(refreshing = true) }

    @Composable
    private fun Inbox(refreshing: Boolean) {
        compose.mainClock.autoAdvance = false
        PullToRefresh(refreshing, {}, Modifier.height(220.dp)) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                SettingRow("Lunch on Friday?", {}, description = "Mira Chen")
                SettingRow("Invoice 2026-031", {}, description = "Tomas Berg")
                SettingRow("Trip photos", {}, description = "Lena Park")
            }
        }
    }

    private companion object {
        const val SPIN_MILLIS = 300L
        const val STEPS = 10

        /** Pixels the finger moves, which move the rows by about 50 dp. */
        const val PULL = 280f
    }
}
