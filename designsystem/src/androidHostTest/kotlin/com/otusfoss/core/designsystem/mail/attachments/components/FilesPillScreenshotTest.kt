package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class FilesPillScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** One file, two files of two kinds, and three kinds, which fall back to the paperclip. */
    @Test
    fun kinds() =
        compose.screenshot("files_pill") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FilesPill(listOf(AttachmentKind.Pdf), {})
                FilesPill(listOf(AttachmentKind.Pdf, AttachmentKind.Image, AttachmentKind.Image), {})
                FilesPill(
                    listOf(AttachmentKind.Pdf, AttachmentKind.Image, AttachmentKind.Sheet, AttachmentKind.Text),
                    {},
                )
            }
        }
}
