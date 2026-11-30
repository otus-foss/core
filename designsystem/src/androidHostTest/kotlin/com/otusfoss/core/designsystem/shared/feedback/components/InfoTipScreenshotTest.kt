package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class InfoTipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** The question mark after a title. */
    @Test
    fun closed() = compose.screenshot("info_tip") { Title() }

    /** Tapped, it opens the text in a sheet. */
    @Test
    fun open() =
        compose.screenScreenshot("info_tip_open", act = {
            onNodeWithContentDescription("About Alerts").performClick()
        }) { Title() }

    @Composable
    private fun Title() =
        Row(horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.CenterVertically) {
            Text("Alerts")
            InfoTip(
                InfoText(
                    "Alerts",
                    listOf(
                        "Alerts show on this device only, when new mail arrives in the folders you choose.",
                        "People who share a folder with you get their own alerts, set on their devices.",
                    ),
                ),
            )
        }
}
