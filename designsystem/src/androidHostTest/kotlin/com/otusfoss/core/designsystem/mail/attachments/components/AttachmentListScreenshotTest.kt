package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AttachmentListScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val actions = AttachmentActions(onOpen = {}, onSave = {}, onSaveAll = {})

    @Test
    fun severalFiles() =
        compose.screenshot("attachment_list") { AttachmentList(FILES, "3 attachments · 4.2 MB", actions) }

    @Test
    fun severalFilesLight() =
        compose.screenshot("attachment_list_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            AttachmentList(FILES, "3 attachments · 4.2 MB", actions)
        }

    @Test
    fun oneFile() =
        compose.screenshot("attachment_list_single") {
            AttachmentList(FILES.take(1), "1 attachment · 240 KB", actions)
        }

    private companion object {
        val FILES =
            listOf(
                AttachmentFile("Q4-plan-v3.pdf", "PDF · 240 KB · 4 pages", AttachmentKind.Pdf, label = "PDF"),
                AttachmentFile(
                    "Quarterly-numbers-for-the-whole-team-final-version.xlsx",
                    "Spreadsheet · 1.9 MB",
                    AttachmentKind.Sheet,
                    label = "XLS",
                ),
                AttachmentFile("notes.txt", "Text · 2 KB", AttachmentKind.Text, label = "TXT"),
            )
    }
}
