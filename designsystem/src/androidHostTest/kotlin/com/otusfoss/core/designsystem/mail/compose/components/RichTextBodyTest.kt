package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.text.TextRange
import com.otusfoss.core.designsystem.mail.compose.elements.RichBlock
import com.otusfoss.core.designsystem.mail.compose.elements.RichText
import com.otusfoss.core.designsystem.theme.tokens.editing.ComposeTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@RunWith(RobolectricTestRunner::class)
class RichTextBodyTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectedTextStaysSelectedWhenTheScreenChanges() {
        val text = RichText("<p>Greetings from Zurich</p>")
        var label by mutableStateOf("Message")
        compose.setContent { RichTextBody(text, "Write your message", label = label) }
        val editor = compose.onNode(hasSetTextAction())
        editor.performClick()
        editor.performTextInputSelection(TextRange(15, 21))
        label = "Reply"
        compose.waitForIdle()
        assertEquals(TextRange(15, 21), (text.blocks.single() as RichBlock.Text).state.selection)
    }

    @Test
    fun anImageWithoutAPreviewCanStillBeSelected() {
        val text = RichText("<p>Our logo</p><img src=\"logo\"><p>Best</p>")
        compose.setContent { RichTextBody(text, "Write your message") }

        compose.onNodeWithContentDescription("Image").performClick()

        compose.runOnIdle { assertNotNull(text.selectedImageSizing()) }
    }

    @Test
    fun fullIsChosenWhereTheTextIsExactlyAsWideAsAPreset() {
        val text = RichText("<img src=\"logo\">")
        val width = ComposeTokens.inlineImageLarge + PageTokens.textInset * 2
        compose.setContent { RichTextBody(text, "Write your message", Modifier.width(width)) }
        compose.onNodeWithContentDescription("Image").performClick()

        compose.runOnIdle {
            val sizing = assertNotNull(text.selectedImageSizing())
            assertEquals("Full", sizing.presets.single { it.width == sizing.width }.name)
        }
    }
}
