package com.otusfoss.core.designsystem.mail.read.html

import com.otusfoss.core.designsystem.mail.read.elements.hasOwnColors
import com.otusfoss.core.designsystem.mail.read.elements.hasOwnLayout
import com.otusfoss.core.designsystem.mail.read.elements.sandboxedHtml
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

class HtmlScanTest {
    private val key = RenderKey("k1")

    @Test
    fun tagsWithoutAnEndTakeLinearTime() {
        listOf(
            "<a ".repeat(70_000),
            "<style>".repeat(30_000),
            "<img ".repeat(40_000),
            "<a color=".repeat(20_000),
            "<iframe ".repeat(70_000),
            "<iframe>".repeat(40_000),
            "<iframe src=x></iframe><input>".repeat(20_000),
            "<!-- -->".repeat(50_000),
            "<!-- --!>".repeat(50_000),
        ).forEach { html ->
            withinBudget {
                hasOwnColors(html)
                hasOwnLayout(html)
                sandboxedHtml(html, loadRemote = false, OtusPalette.Otus, key, placeholders = true)
                offlineHtml(html)
            }
        }
    }

    @Test
    fun aLongUnquotedImageSourceStaysAsItIs() {
        val html = "<p>Hi</p><img src=data:image/png;base64," + "A".repeat(100_000) + ">"
        withinBudget { assertEquals(html, withImagePlaceholders(html, key)) }
    }

    @Test
    fun deepNestingSealsInLinearTime() {
        val html = "<a>".repeat(70_000) + "</table>".repeat(20_000)
        withinBudget { assertTrue(sealedHtml(html).endsWith("</a>".repeat(70_000))) }
    }

    @Test
    fun aLongRunOfBracketsInTextTakesLinearTime() {
        val text = "[".repeat(40_000) + "[Otus](https://otus.example)"
        withinBudget { assertTrue(textHtml(text).endsWith("<a href=\"https://otus.example\">Otus</a>")) }
    }

    @Test
    fun attributesFollowTheBrowsersRules() {
        val html = "<IMG/SRC=https://a.example/x.png Alt='a > b' src=\"second\" hidden width = 20>"
        val tag = scanHtml(html).tags.single()
        assertEquals("img", tag.name)
        assertEquals(
            mapOf("src" to "https://a.example/x.png", "alt" to "a > b", "hidden" to "", "width" to "20"),
            tag.attributes,
        )
    }

    @Test
    fun aQuoteOpensAValueOnlyRightAfterTheEqualsOfAName() {
        listOf(
            "<img width=2 height=1 a=b=\"c><b>seen</b>\">",
            "<img width=2 height=1 =\"c><b>seen</b>\">",
            "<img width=2 height=1 a=\"b\"=\"c><b>seen</b>\">",
            "<img width=2 height=1 a=b=\"c><b>seen</b>",
        ).forEach { html ->
            val names = scanHtml(html).tags.map { (if (it.closing) "/" else "") + it.name }
            assertEquals(listOf("img", "b", "/b"), names, html)
        }
    }

    @Test
    fun aQuotedValueHidesTheTagsInIt() {
        val html = "<p a=b=\"c title=\"x><img width=2 height=1 alt='\"><b>seen</b>'>\">"
        val tags = scanHtml(html).tags
        assertEquals(listOf("p", "b", "b"), tags.map { it.name })
        assertEquals("x><img width=2 height=1 alt='", tags.first().attributes["title"])
    }

    @Test
    fun onlyAnAsciiLetterStartsATag() {
        val html = "<\u00E9 a=\"><img src=https://evil.example/t.gif width=2 height=1>\">"
        assertEquals(listOf("img"), scanHtml(html).tags.map { it.name })
        assertFalse("evil.example" in withImagePlaceholders(html, key))
        assertEquals(listOf("lin\u212A"), scanHtml("<LIN\u212A href=x>").tags.map { it.name })
    }

    @Test
    fun anEndTagWithoutALetterIsABogusComment() {
        val names = scanHtml("</ a=\"x><b>seen</b>\"></><i>").tags.map { (if (it.closing) "/" else "") + it.name }
        assertEquals(listOf("b", "/b", "i"), names)
    }

    @Test
    fun commentsEndWhereABrowserEndsThem() {
        listOf("<!-- a --!>", "<!-- a ---->", "<!-->", "<!--->", "<!----!>").forEach { comment ->
            assertEquals(listOf("img"), scanHtml("$comment<img src=x>").tags.map { it.name }, comment)
        }
        listOf("<!--!>", "<!---!>").forEach { open ->
            val html = "$open<style>--><img src=x>"
            assertEquals(listOf("img"), scanHtml(html).tags.map { it.name }, html)
        }
    }

    @Test
    fun rawTextEndsOnlyAtItsNameInAsciiCase() {
        val html = "<style></\u017Ftyle><textarea></STYLE><img src=x>"
        assertEquals(listOf("style", "style", "img"), scanHtml(html).tags.map { it.name })
    }

    @Test
    fun markupCutOffAtAnEndTagStaysClosed() {
        assertEquals("<a>click</a>", sealedHtml("<a>click</"))
        listOf("<style>a</style ", "<style>a</style/", "<style>a</style x=\"1").forEach { html ->
            assertEquals("<style>a</style>", sealedHtml(html), html)
        }
    }

    @Test
    fun aSlashMarksATagSelfClosingOnlyRightBeforeItsEnd() {
        val tags = scanHtml("<svg/><path d=a/><g / >").tags
        assertEquals(listOf(true, false, false), tags.map { it.selfClosing })
        assertEquals("a/", tags[1].attributes["d"])
    }

    @Test
    fun onlyRealImageTagsBecomePlaceholders() {
        val kept =
            "<!-- <img src=https://t.example/c.png> --><p title=\"<img src=https://t.example/t.png>\">" +
                "<style>p{background:url(x)}</style><textarea><img src=https://t.example/a.png></textarea>"
        assertEquals(kept, withImagePlaceholders(kept, key))
        val blocked = withImagePlaceholders("<img/src=https://t.example/s.png>", key)
        assertFalse("t.example" in blocked)
        assertContains(blocked, "<a href=\"otus-images:show?k=k1\"")
    }

    @Test
    fun colorsAndLayoutComeFromTagsAndStyleSheetsOnly() {
        assertTrue(hasOwnColors("<span style=\"font-weight:bold;COLOR:red\">"))
        assertTrue(hasOwnColors("<style type=\"text/css\">\n.x { color : red }\n</style>"))
        assertTrue(hasOwnLayout("<div style='background-image:url(x)'>"))
        assertTrue(hasOwnLayout("<TABLE width=600>"))
        assertFalse(hasOwnColors("<p style=\"border-color:red\">a color = red</p>"))
        assertFalse(hasOwnColors("<!-- <font color=red> -->"))
        assertFalse(hasOwnLayout("<p>a &lt;table&gt; of contents</p>"))
    }

    private fun withinBudget(block: () -> Unit) {
        val start = TimeSource.Monotonic.markNow()
        block()
        val elapsed = start.elapsedNow()
        assertTrue(elapsed < BUDGET, "Took $elapsed")
    }

    private companion object {
        /** Far above the linear scan's few milliseconds, and far below the seconds to minutes backtracking took. */
        val BUDGET = 2.seconds
    }
}
