package com.otusfoss.core.designsystem.mail.compose.elements

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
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
    fun anImageInAListKeepsTheItemsAroundItInTheList() {
        val text = RichText("<ul><li>One</li><li>Two</li><li>Three</li></ul>")
        val block = text.blocks.single() as RichBlock.Text
        block.state.selection = TextRange("• One".length)
        text.images.insert("cid:a")
        assertEquals("<ul><li>One</li></ul>", text.blocks.first().html)
        assertEquals("<ul><li>Two</li><li>Three</li></ul>", text.blocks.last().html)
    }

    @Test
    fun aNumberedListCutByAnImageGoesOnCounting() {
        val text = RichText("<ol><li>One</li><li><img src=\"cid:a\">Two</li><li>Three</li></ol>")
        assertEquals("<ol><li>One</li></ol>", text.blocks.first().html)
        assertEquals("<ol start=\"2\"><li>Two</li><li>Three</li></ol>", text.blocks.last().html)
    }

    @Test
    fun formattingAroundAnImageStaysOnBothSides() {
        val text = RichText("<p><b>Big <img src=\"cid:a\"> news</b></p>")
        assertTrue(
            text.blocks
                .first()
                .html
                .contains("<b>Big"),
            text.html,
        )
        assertTrue(
            text.blocks
                .last()
                .html
                .contains("news</b>"),
            text.html,
        )
    }

    @Test
    fun theSecondCopyOfAnImageIsSizedAndDescribedOnItsOwn() {
        val text = RichText("<img src=\"cid:a\" width=\"120\"><img src=\"cid:a\" width=\"200\">")
        val copies = text.blocks.filterIsInstance<RichBlock.Image>()
        text.selected = copies.last()
        assertEquals(200.dp, text.images.width("cid:a"))
        text.images.resize("cid:a", 180.dp)
        text.images.describe("cid:a", "Map")
        assertEquals(listOf(120.dp, 180.dp), copies.map { it.width })
        assertEquals(listOf("", "Map"), copies.map { it.description })
    }

    @Test
    fun replacingAnImageSwapsEveryCopyOfIt() {
        val text = RichText("<img src=\"cid:a\" width=\"120\"><img src=\"cid:a\" width=\"200\">")
        text.selected = text.blocks.filterIsInstance<RichBlock.Image>().last()
        text.images.replace("cid:a", "cid:b")
        val copies = text.blocks.filterIsInstance<RichBlock.Image>()
        assertEquals(listOf("cid:b", "cid:b"), copies.map { it.source })
        assertEquals(listOf(120.dp, 200.dp), copies.map { it.width })
        assertSame(copies.last(), text.selected)
    }

    @Test
    fun aQuoteInAnImageSourceStaysInTheSource() {
        assertEquals(
            "<img src=\"cid:a&quot; onerror=&quot;x\" style=\"max-width:100%\">",
            imageHtml("cid:a\" onerror=\"x"),
        )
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
