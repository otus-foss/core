package com.otusfoss.core.designsystem.mail.quickview.components

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.mail.attachments.components.AttachmentActions
import com.otusfoss.core.designsystem.mail.attachments.components.AttachmentFile
import com.otusfoss.core.designsystem.mail.attachments.components.AttachmentKind
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class QuickFilesScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val actions = AttachmentActions(onOpen = {}, onSave = {}, onSaveAll = {})

    @Test
    fun oneFile() = compose.screenshot("quick_files_one") { QuickFiles(FILES.take(1), actions, Modifier.width(344.dp)) }

    @Test
    fun twoFiles() =
        compose.screenshot("quick_files_two") { QuickFiles(FILES.take(2), actions, Modifier.width(344.dp)) }

    @Test
    fun scrolling() = compose.screenshot("quick_files_scrolling") { QuickFiles(FILES, actions, Modifier.width(344.dp)) }

    private companion object {
        val FILES =
            listOf(
                AttachmentFile("Q4-plan-v3.pdf", "240 KB", AttachmentKind.Pdf, label = "PDF"),
                AttachmentFile(
                    "Quarterly numbers for the whole team.xlsx",
                    "1.9 MB",
                    AttachmentKind.Sheet,
                    label = "XLS",
                ),
                AttachmentFile("notes.txt", "2 KB", AttachmentKind.Text, label = "TXT"),
                AttachmentFile("photos.zip", "18 MB", AttachmentKind.Archive, label = "ZIP"),
            )
    }
}
