package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AttachmentChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun chips() =
        compose.screenshot("attachment_chip") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AttachmentChip("Q4-plan-v3.pdf", "240 KB", {})
                AttachmentChip("Quarterly-report-final-with-appendices-and-notes.pdf", "Uploading…", {})
            }
        }

    @Test
    fun menuOpen() =
        compose.screenScreenshot("attachment_chip_menu", act = {
            onNodeWithContentDescription("whiteboard.jpg, Upload failed").performClick()
        }) {
            Box(Modifier.padding(16.dp)) {
                AttachmentChip(
                    "whiteboard.jpg",
                    "Upload failed",
                    {},
                    actions = listOf(UiAction("Retry") {}, UiAction("Show in message") {}),
                )
            }
        }
}
