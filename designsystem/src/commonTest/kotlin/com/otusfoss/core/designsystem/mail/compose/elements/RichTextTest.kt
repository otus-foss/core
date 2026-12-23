package com.otusfoss.core.designsystem.mail.compose.elements

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RichTextTest {
    @Test
    fun anImageInTheHtmlSplitsTheTextAroundIt() {
        val text = RichText("<p>Before</p><img src=\"cid:a\"><p>After</p>")
        assertEquals(listOf("cid:a"), text.images.sources)
        assertEquals("Before\nAfter", text.text)
        assertTrue(text.html.contains("<img src=\"cid:a\""))
    }

    @Test
    fun plainTextKeepsEachParagraphAndListItemOnItsOwnLine() {
        assertEquals(
            "Hi Ada,\n\nsee you soon.\nGrace",
            RichText("<p>Hi Ada,</p><p></p><p>see you soon.</p><p>Grace</p>").text,
        )
        assertEquals("Hi Ada,\nsee you soon.", RichText("Hi Ada,<br>see you soon.").text)
        assertEquals("Bring:\n• Bread\n• Milk", RichText("<p>Bring:</p><ul><li>Bread</li><li>Milk</li></ul>").text)
        assertEquals("1. Bread\n2. Milk", RichText("<ol><li>Bread</li><li>Milk</li></ol>").text)
    }

    @Test
    fun typedLinesStayApartInPlainText() {
        val text = RichText()
        (text.blocks.single() as RichBlock.Text).state.setText("One\nTwo")
        assertEquals("One\nTwo", text.text)
    }

    @Test
    fun anInsertedImageGoesAtTheCursorAndTypingGoesOnAfterIt() {
        val text = RichText("<p>Hello</p>")
        text.images.insert("cid:a")
        assertEquals(listOf("cid:a"), text.images.sources)
        val blocks = text.blocks
        assertEquals(3, blocks.size)
        assertTrue(blocks[1] is RichBlock.Image)
        assertEquals<RichBlock?>(blocks.last(), text.active)
    }

    @Test
    fun removingAnImageJoinsTheTextAroundIt() {
        val text = RichText("<p>Before</p><img src=\"cid:a\"><p>After</p>")
        text.images.remove("cid:a")
        assertEquals(1, text.blocks.size)
        assertTrue(text.images.sources.isEmpty())
        assertTrue(text.text.startsWith("Before") && text.text.endsWith("After"))
    }

    @Test
    fun theTextWithoutImagesKeepsEverythingAroundThem() {
        val text = RichText("<p>Before</p><img src=\"cid:a\"><p>After</p>")
        assertEquals("<p>Before</p><p>After</p>", text.htmlWithoutImages)
        assertEquals("", RichText("<img src=\"cid:a\">").htmlWithoutImages)
    }

    @Test
    fun anImageTagReadsBackAsItWasWritten() {
        val tag = imageTags(imageHtml("cid:a", 120.dp, "a < \"b\" & c")).single()
        assertEquals("cid:a", tag.source)
        assertEquals(120, tag.width)
        assertEquals("a < \"b\" & c", tag.description)
    }
}
