package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.mail.read.components.ContextLines
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class AttachmentsLineTest {
    @get:Rule
    val compose = createComposeRule()

    private val taps = mutableListOf<String>()
    private val actions =
        AttachmentActions(
            onOpen = { taps += "open $it" },
            onSave = { taps += "save $it" },
            onSaveAll = { taps += "save all" },
        )
    private val files =
        listOf(
            AttachmentFile("Q4-plan-v3.pdf", "PDF · 240 KB", AttachmentKind.Pdf),
            AttachmentFile("whiteboard.jpg", "Image · 2.1 MB", AttachmentKind.Image),
            AttachmentFile("numbers.xlsx", "Spreadsheet · 1.9 MB", AttachmentKind.Sheet),
        )

    @Test
    fun lines() = compose.screenshot("attachments_line") { Lines() }

    @Test
    fun linesLight() =
        compose.screenshot("attachments_line_light", palette = ThemeChoice(ThemeBase.Light).palette) { Lines() }

    @Test
    fun oneFileOpensFromItsLineAndSavesFromItsButton() {
        compose.screenshot("attachments_line_one") { Files(1, open = false) }
        compose.onNodeWithText("Q4-plan-v3.pdf").performClick()
        compose.onNodeWithText("Save").performClick()
        assertEquals(listOf("open 0", "save 0"), taps)
    }

    @Test
    fun severalFilesEachOpenAndSaveTogether() {
        compose.screenshot("attachments_line_open") { Files(3, open = true) }
        compose.onNodeWithText("whiteboard.jpg").performClick()
        compose.onNodeWithText("Save all").performClick()
        assertEquals(listOf("open 1", "save all"), taps)
    }

    @Composable
    private fun Lines() =
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Files(1, open = false)
            Files(3, open = false)
            Files(3, open = true)
        }

    @Composable
    private fun Files(
        count: Int,
        open: Boolean,
    ) = ContextLines { AttachmentsLine(files.take(count), "4.2 MB", open, onToggle = {}, actions) }
}
