package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.text.TextRange
import com.otusfoss.core.designsystem.mail.compose.elements.RichBlock
import com.otusfoss.core.designsystem.mail.compose.elements.RichText
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
