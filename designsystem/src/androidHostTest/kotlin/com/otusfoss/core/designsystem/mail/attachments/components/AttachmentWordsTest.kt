package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.mail.read.components.MailWords
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class AttachmentWordsTest {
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
    fun files() = compose.screenshot("attachment_words") { Rows() }

    @Test
    fun filesLight() =
        compose.screenshot("attachment_words_light", palette = ThemeChoice(ThemeBase.Light).palette) { Rows() }

    @Test
    fun oneFileOpensFromItsNameAndSavesFromItsArrow() {
        compose.screenshot("attachment_word_one") { Files(1) }
        compose.onNodeWithText("Q4-plan-v3.pdf").performClick()
        compose.onNodeWithContentDescription("Save Q4-plan-v3.pdf").performClick()
        assertEquals(listOf("open 0", "save 0"), taps)
    }

    @Test
    fun severalFilesEachOpenAndSaveTogether() {
        compose.screenshot("attachment_card") { AttachmentCard(files, actions) }
        compose.onNodeWithText("whiteboard.jpg").performClick()
        compose.onNodeWithText("Save all").performClick()
        assertEquals(listOf("open 1", "save all"), taps)
    }

    @Composable
    private fun Rows() =
        Column {
            Files(1)
            Files(3)
            AttachmentCard(files, actions)
        }

    @Composable
    private fun Files(count: Int) =
        MailWords(listOf(attachmentWord(files.take(count), "4.2 MB", open = false, onToggle = {}, actions)))
}
