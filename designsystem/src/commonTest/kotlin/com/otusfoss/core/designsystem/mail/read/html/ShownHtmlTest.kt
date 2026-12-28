package com.otusfoss.core.designsystem.mail.read.html

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTimedValue

/** What [shownHtml] leaves of a mail, and what a reader of it keeps. */
class ShownHtmlTest {
    /** The words left of [html]. */
    private fun words(html: String) =
        shownHtml(html)
            .replace(Regex("<style>.*?</style>"), "")
            .replace(Regex("<[^>]*>"), " ")
            .split(' ', '\n')
            .filter(String::isNotEmpty)
            .joinToString(" ")

    private fun styled(style: String) = words("<div style=\"$style\">x</div>kept")

    @Test
    fun eachWayOfHidingTakesItsText() {
        listOf(
            "display:none",
            "visibility:hidden",
            "opacity:0",
            "font-size:0",
            "font:0/0 a",
            "max-height:0",
            "height:0;overflow:hidden",
            "position:absolute;left:-9999px",
            "position:fixed;top:-999em",
            "margin-left:-9999px",
            "text-indent:-9999px",
            "color:#FFF",
            "color:white",
            "color:rgb(255, 255, 255)",
            "color:transparent",
            "color:#123456;background:#123456",
            "d\\69 splay:n\\6f ne",
        ).forEach { assertEquals("kept", styled(it), it) }
    }

    @Test
    fun aStyleThatDoesNotHideKeepsItsText() {
        listOf(
            "height:0",
            "left:-9999px",
            "position:relative;left:-2px",
            "text-indent:2em",
            "font:700 14px/1.4 Arial",
            "color:#000",
            "color:#fff;background:#000000",
            "color:#fff;background:url(hero.jpg) no-repeat",
            "color:#fff;background:linear-gradient(red,blue)",
        ).forEach { assertEquals("x kept", styled(it), it) }
    }

    @Test
    fun theRulesOfItsOwnStyleSheetCount() {
        val sheet =
            "<style>/* preview */ .pre, #gone, small { display: none } .back { display: block } " +
                "@media (max-width: 600px) { p { display: none } } .a .b { display: none } " +
                "div { color: red !important }</style>"

        fun read(content: String) = words("$sheet$content")
        assertEquals("", read("<span class=\"x pre\">a</span><i id=\"gone\">b</i><small>c</small>"))
        // The class comes after the tag, the id and the inline style after the class.
        assertEquals("a b", read("<small class=\"back\">a</small><small style=\"display:block\">b</small>"))
        assertEquals("a b", read("<p>a</p><div class=\"b\">b</div>"))
        assertEquals("a", read("<div style=\"color:#fff\">a</div>"))
    }

    @Test
    fun anElementInsideCanSetBackWhatItInherits() {
        val column = "<div style=\"font-size:0\">gap<div style=\"font-size:13px\">Due</div></div>"
        assertEquals("Due", words(column))
        assertEquals("seen", words("<div style=\"visibility:hidden\">a<b style=\"visibility:visible\">seen</b></div>"))
        assertEquals("seen", words("<div style=\"color:#fff\">a<b style=\"background:#333\">seen</b></div>"))
        // A link takes the browser's color, not the white around it.
        assertEquals("link", words("<div style=\"color:#fff\">a<a href=\"https://e.example\">link</a></div>"))
        assertEquals("", words("<div style=\"opacity:0\"><b style=\"opacity:1\">gone</b></div>"))
    }

    @Test
    fun aDarkMailKeepsItsLightText() {
        val dark = "<style>body { background-color: #000 } td { color: #000 }</style>"
        assertEquals("Hello", words("$dark<p style=\"color:#fff\">Hello</p><table><tr><td>Gone</td></tr></table>"))
        assertEquals("Hi", words("<body bgcolor=\"#000000\" text=\"#ffffff\"><font color=\"ffffff\">Hi</font></body>"))
        assertEquals("Buy", words("<table><tr><td bgcolor=\"0066CC\" style=\"color:#fff\">Buy</td></tr></table>"))
    }

    @Test
    fun hostileMarkupAndStyleSheetsAreReadInOnePass() {
        val rules = "<style>" + "a,".repeat(20_000) + "b{" + "color:red;".repeat(20_000) + "}" + "{".repeat(20_000)
        val classes = "<p class=\"" + "c ".repeat(50_000) + "\">x</p>"
        val pages =
            listOf(
                "$rules</style>$classes",
                "<style>" + "a".repeat(200_000) + "{content:'x'}" + "/*".repeat(50_000) + "</style>x",
                "<div>".repeat(100_000) + "</span></table>".repeat(50_000),
                "<div style=\"" + "display:none;x:y;".repeat(50_000) + "\">x</div>",
            )
        pages.forEach { page ->
            val time = measureTimedValue { withLinkMarks("$page<a href=\"https://e.example\">x</a>", RenderKey("n")) }
            assertTrue(time.duration < 5.seconds, "${page.take(20)} took ${time.duration}")
            assertTrue(measureTimedValue { shownHtml(page) }.duration < 5.seconds, page.take(20))
        }
    }
}
