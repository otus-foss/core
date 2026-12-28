package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class AttachmentChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // Uploaded, on its way, failed, and a name too long for the chip.
    @Test
    fun chips() = show("attachment_chip", ThemeBase.Otus)

    @Test
    fun light() = show("attachment_chip_light", ThemeBase.Light)

    @Test
    fun aFailedChipRetriesInsteadOfOpeningItsMenu() {
        var retries = 0
        var shown = 0
        compose.setContent {
            OtusTheme {
                Box(Modifier.padding(16.dp)) {
                    AttachmentChip(
                        "whiteboard.jpg",
                        "Couldn't upload",
                        {},
                        state = UploadState.Failed,
                        onRetry = { retries++ },
                        actions = listOf(UiAction("Show in message") { shown++ }),
                    )
                }
            }
        }
        val chip = compose.onNodeWithContentDescription("whiteboard.jpg, Couldn't upload")
        // A screen reader reaches what the menu would hold.
        val spoken = chip.fetchSemanticsNode().config[SemanticsActions.CustomActions].single()
        assertEquals("Show in message", spoken.label)
        compose.runOnIdle { spoken.action() }
        assertEquals(1, shown)
        chip.performClick()
        assertEquals(1, retries)
        compose.onNodeWithText("Show in message").assertDoesNotExist()

        chip.performTouchInput { longClick() }

        compose.onNodeWithText("Show in message").assertExists()
        compose.onNodeWithText("Retry upload").performClick()
        compose.runOnIdle { assertEquals(2, retries) }
    }

    private fun show(
        name: String,
        theme: ThemeBase,
    ) = compose.screenshot(name, palette = ThemeChoice(theme).palette) {
        OnPage {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AttachmentChip("Q4-plan-v3.pdf", "240 KB", {})
                AttachmentChip("Site-visit.mov", "Uploading…", {}, state = UploadState.Uploading)
                AttachmentChip("whiteboard.jpg", "Couldn't upload", {}, state = UploadState.Failed)
                AttachmentChip("Quarterly-report-final-with-appendices-and-notes.pdf", "1.2 MB", {})
            }
        }
    }

    @Test
    fun menuOpen() =
        compose.screenScreenshot("attachment_chip_menu", act = {
            onNodeWithContentDescription("whiteboard.jpg, 1.8 MB").performClick()
        }) {
            Box(Modifier.padding(16.dp)) {
                AttachmentChip(
                    "whiteboard.jpg",
                    "1.8 MB",
                    {},
                    actions = listOf(UiAction("Show in message") {}),
                )
            }
        }
}
