package com.otusfoss.core.designsystem.mail.compose.elements

import androidx.compose.ui.text.TextRange
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import kotlin.test.Test
import kotlin.test.assertEquals

private const val TEMPLATE = "<p>We're <b>open</b>.</p><p>Drop by.</p>"

@OptIn(ExperimentalRichTextApi::class)
class RichTextInsertTest {
    @Test
    fun emptyTextTakesTheTemplateAsWritten() {
        val text = RichText()
        text.insert(TEMPLATE)
        assertEquals(RichText(TEMPLATE).html, text.html)
        assertEquals("We're open.\nDrop by.", text.text)
        assertEquals(TextRange(text.text.length), text.cursor())
    }

    @Test
    fun atTheEndOfALineItStartsAParagraphAfterABlankLine() {
        val text = RichText("<p>Hi Ruby,</p>")
        text.insert(TEMPLATE)
        assertEquals("<p>Hi Ruby,</p><br><p>We're <b>open</b>.</p><p>Drop by.</p>", text.html)
        assertEquals(TextRange(text.text.length), text.cursor())
    }

    @Test
    fun beforeAnotherLineTheCursorStaysAfterTheTemplate() {
        val text = RichText("<p>Hello</p><p>Bye</p>")
        text.focusAt(5)
        text.insert(TEMPLATE)
        assertEquals("<p>Hello</p><br><p>We're <b>open</b>.</p><p>Drop by.</p><p>Bye</p>", text.html)
        assertEquals("Hello\n\nWe're open.\nDrop by.", text.text.take(text.cursor().start))
    }

    @Test
    fun midSentenceItGoesInAtTheCursor() {
        val text = RichText("<p>Hello world</p>")
        text.focusAt(6)
        text.insert("<p>big </p>")
        assertEquals("Hello big world", text.text)
        assertEquals(TextRange(10), text.cursor())
    }

    @Test
    fun aSelectionIsKeptAndTheTemplateFollowsIt() {
        val text = RichText("<p>Hello world</p>")
        text.focusAt(0, 6)
        text.insert("<p>big </p>")
        assertEquals("Hello big world", text.text)
    }

    @Test
    fun aSelectedLastWordIsKeptAndTheTemplateStartsAParagraph() {
        val text = RichText("<p>Greetings from Zurich</p>")
        text.focusAt(15, 21)
        text.insert("<p>See you.</p>")
        assertEquals("<p>Greetings from Zurich</p><br><p>See you.</p>", text.html)
    }

    @Test
    fun onAnEmptyLineNoBlankLineIsAdded() {
        val text = RichText("<p>Hi Ruby,</p><br><br>")
        text.focusAt(10)
        text.insert("<p>See you.</p>")
        assertEquals("<p>Hi Ruby,</p><br><p>See you.</p><br>", text.html)
    }

    @Test
    fun aListTemplateStaysAList() {
        val text = RichText("<p>Bring:</p>")
        text.insert("<ul><li>Keys</li><li>Card</li></ul>")
        assertEquals("<p>Bring:</p><br><ul><li>Keys</li><li>Card</li></ul>", text.html)
    }

    @Test
    fun emptyTextKeepsTheFirstItemOfAListInTheList() {
        val list = "<ul><li>Keys</li><li>Card</li></ul>"
        val text = RichText()
        text.insert(list)
        assertEquals(list, text.html)
        val history = (text.blocks.single() as RichBlock.Text).state.history
        history.undo()
        assertEquals("", text.html)
        history.redo()
        assertEquals(list, text.html)
    }

    @Test
    fun oneUndoTakesTheTemplateOutAndRedoPutsItBack() {
        val text = RichText("<p>Hi Ruby,</p>")
        text.insert(TEMPLATE)
        val inserted = text.html
        val history = (text.blocks.single() as RichBlock.Text).state.history
        history.undo()
        assertEquals("<p>Hi Ruby,</p>", text.html)
        history.redo()
        assertEquals(inserted, text.html)
    }

    private fun RichText.focusAt(
        start: Int,
        end: Int = start,
    ) {
        val block = blocks.single() as RichBlock.Text
        block.state.selection = TextRange(start, end)
        active = block
    }

    private fun RichText.cursor(): TextRange = (blocks.last() as RichBlock.Text).state.selection
}
