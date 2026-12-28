package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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

    @Test
    fun aTextTallerThanTheSheetScrollsToItsEnd() {
        val paragraphs = List(12) { "Paragraph $it. Images download in the background when mail arrives." }
        compose.setContent { InfoTip(InfoText("Remote images", paragraphs)) }
        compose.onNodeWithContentDescription("About Remote images").performClick()
        compose
            .onNodeWithText(paragraphs.last())
            .performScrollTo()
            .assertIsDisplayed()
    }
}
