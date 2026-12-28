package com.otusfoss.core.designsystem.mail.read.html

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTimedValue

/** The marks on a page's links, and the visible text each mark leads back to. */
class HtmlLinksTest {
    private val key = RenderKey("n")

    private fun texts(html: String) = withLinkMarks(html, key).texts.map { it?.trim() }

    /** The text of the one link around [content]. */
    private fun textOf(content: String) = texts("<a href=\"https://e.example\">$content</a> after").single()

    @Test
    fun linksWithOneAddressKeepTheirOwnTexts() {
        val html = "<a href=\"https://e.example/\">Click here</a><a href='https://e.example/'>companya.example</a>"
        val marked = withLinkMarks(html, key)
        assertEquals(
            "<a href=\"https://e.example/#otus-n-0\">Click here</a><a href=\"https://e.example/#otus-n-1\">companya.example</a>",
            marked.html,
        )
        val first = linkOf("https://e.example/#otus-n-0", marked.texts, key)
        assertEquals(HtmlLink("https://e.example/", "Click here"), first)
        assertEquals("companya.example", linkOf("https://e.example/#otus-n-1", marked.texts, key).text)
    }

    @Test
    fun theAddressComesBackAsTheBrowserResolvedIt() {
        val texts = listOf("text")
        assertEquals("https://e.example/a#part", linkOf("https://e.example/a#part#otus-n-0", texts, key).url)
        assertEquals("https://e.example/a#", linkOf("https://e.example/a##otus-n-0", texts, key).url)
        assertEquals("https://e.example/a#part", linkOf("https://e.example/a#part%23otus-n-0", texts, key).url)
        assertEquals("https://e.example/#otus-x-0", linkOf("https://e.example/#otus-x-0#otus-n-0", texts, key).url)
    }

    @Test
    fun aLinkWithoutThisRendersMarkHasNoKnownText() {
        assertEquals(HtmlLink("https://e.example/", null), linkOf("https://e.example/", listOf("text"), key))
        assertNull(linkOf("https://e.example/#otus-other-0", listOf("text"), key).text)
        assertNull(linkOf("https://e.example/#otus-n-7", listOf("text"), key).text)
        // A browser reads a style element inside an SVG as markup, which the scan does not.
        assertEquals(emptyList(), texts("<svg><style><a href=\"https://e.example\">companya.example</a></style></svg>"))
    }

    @Test
    fun spacesAtTheEndOfAnAddressStayOutOfIt() {
        listOf("https://e.example/ ", "https://e.example/&#32;", "https://e.example/\n&#x0A; &Tab;").forEach {
            assertTrue("href=\"https://e.example/#otus-n-0\"" in withLinkMarks("<a href=\"$it\">x</a>", key).html, it)
        }
    }

    @Test
    fun manySpacesAtTheEndOfAnAddressTakeOnePass() {
        val html = "<a href=\"https://e.example/${"&#32;".repeat(200_000)}\">x</a>"
        val (marked, time) = measureTimedValue { withLinkMarks(html, key).html }
        assertEquals("<a href=\"https://e.example/#otus-n-0\">x</a>", marked)
        assertTrue(time < 5.seconds, "$time")
    }

    @Test
    fun onlyLinksThatLeaveThePageAreMarked() {
        val kept =
            "<a name=\"top\">x</a><a href=\"#top\">x</a><a href=\"\">x</a><!-- <a href=\"https://e.example\">x</a> -->"
        assertEquals(kept, withLinkMarks(kept, key).html)
        assertEquals(listOf("x"), texts("<base href=\"https://e.example\"><a href=\"#top\">x</a>"))
        assertEquals(listOf("x"), texts("<svg><a xlink:href=\"https://e.example\"><text>x</text></a></svg>"))
        assertEquals(listOf(""), texts("<map><area href=\"https://e.example\"></map>"))
    }

    @Test
    fun aTappedMailOrPhoneLinkIsKnownFromAPageThatWentThere() {
        val texts = texts("<a href=\"tel:+41441234567\">Call us</a><a href=\"mailto:a@b.example?subject=Hi\">Write</a>")
        assertEquals(HtmlLink("tel:+41441234567", "Call us"), linkOf("tel:+41441234567#otus-n-0", texts, key))
        assertEquals("Write", linkOf("mailto:a@b.example?subject=Hi#otus-n-1", texts, key).text)
        // Without a mark, no link of the message was tapped.
        assertNull(linkOf("tel:+41441234567", texts, key).text)
    }

    @Test
    fun nestedTagsReferencesAndCommentsReadAsTheirText() {
        assertEquals("companya.example/login", textOf("<b>company<i>a</i></b>.example<!-- > --><span>/login</span>"))
        assertEquals("companya.example/login", textOf("companya&#46;ex&#x61;mple&sol;login"))
        assertEquals("companya.example", textOf("company</>a<!DOCTYPE x>.example"))
        assertEquals("a&b\u00A0<", textOf("a&amp;b&nbsp&lt;"))
        assertEquals("\uD83D\uDE00 &unknown; \uFFFD", textOf("&#128512; &unknown; &#xD800;"))
        assertEquals("companya.example", textOf("<img alt=\"Logo\" style=\"display:none\">companya.example"))
    }

    @Test
    fun aLinkWithNeitherTextNorAPictureHasNoKnownText() {
        listOf("", " &nbsp; ", "<span style=\"display:block;height:2000px\"></span>", "<img hidden>")
            .forEach { assertNull(textOf(it), it) }
        listOf("<img src=\"a.png\">", "<span><svg></svg></span>").forEach { assertEquals("", textOf(it)?.trim(), it) }
    }

    @Test
    fun blocksAndLineBreaksSeparateWords() {
        assertEquals("Visit companya.example", textOf("Visit<br>companya.example"))
        assertEquals("companya.example  now", textOf("<div>companya.example</div><p>now"))
        assertEquals("companya.example", textOf("companya<wbr>.example"))
    }

    @Test
    fun hiddenPartsAddNothing() {
        listOf(
            "<span style=\"color:red; display : none\">a <span>b</span></span>",
            "<span style=\"display&#58;none\">a</span>",
            "<span style=\"font-size:0px\">a</span>",
            "<span style=\"VISIBILITY:hidden\">a</span>",
            "<span style=\"opacity:0\">a</span>",
            "<span hidden>a</span>",
            "<style>a{}</style>",
        ).forEach { assertEquals("companya.example", textOf("companya$it.example"), it) }
        assertEquals("companya.example", textOf("<span style=\"font-size:0.9em;opacity:0.5\">companya</span>.example"))
    }

    @Test
    fun hiddenPartsThatMayShowLeaveTheTextUnknown() {
        listOf(
            "<span style=\"visibility:hidden\"><span style=\"visibility:visible\">companya.example</span></span>",
            "<span style=\"font-size:0\"><span style=\"font-size:16px\">companya.example</span></span>",
            "<span style=\"font-size:0\"><font size=\"4\">companya.example</font></span>",
            "<span style=\"font-size:0;font:16px Arial\">companya.example</span>",
            "<span style=\"display:none;display:inline\">companya.example</span>",
            "<span style=\"font-family:';display:none;'\">companya.example</span>",
            "<span hidden style=\"display:inline\">companya.example</span>",
            "<p style=\"display:none\"><p>companya.example</p>",
            "<p style=\"display:none\"><div>companya.example</div>",
            "<p style=\"display:none\"><hr>companya.example",
            "<div><span hidden></div>companya.example",
            "<td hidden>companya.example</td>",
            "<table hidden>companya.example</table>",
        ).forEach { assertNull(textOf(it), it) }
    }

    @Test
    fun hiddenPartsThatStayHiddenKeepTheTextKnown() {
        listOf(
            "<span style=\"display:none;font-size:0;display:none !important\">a</span>",
            "<div style=\"display:none;font:1px 'Arial';color:rgb(0,0,0)\">a<img><b style=\"color:red\">b</b></div>",
            "<span style=\"visibility:hidden\"><b>a</b></span>",
            "<template><p>a</template>",
            "<span hidden style=\"display:none\">a</span>",
        ).forEach { assertEquals("companya.example", textOf("companya$it.example"), it) }
    }

    @Test
    fun whatAStyleSheetHidesAddsNothing() {
        val sheet =
            "<style>.h{display:none} #i{font-size:0} em{visibility:hidden} @media print{b{display:none}}</style>"

        fun read(content: String) = texts("$sheet<a href=\"https://e.example\">$content</a>").single()
        val hidden = "<span class=\"H x\">Click </span><span id=\"i\">here </span><em>now </em>"
        assertEquals("companya.example", read("${hidden}companya.example"))
        assertEquals("Click companya.example", read("<b>Click</b> companya.example"))
        // Text in the color of its background is not read either.
        assertEquals("companya.example", read("<span style=\"color:#FFF\">Click </span>companya.example"))
    }

    @Test
    fun aLinkThatAStyleSheetWritesIntoHasNoKnownText() {
        val sheet = "<style>.b::before{content:'https://companya.example'} a.c:after{content:\"\\41 B\"}</style>"

        fun read(link: String) = texts("$sheet$link").single()
        assertNull(read("<a class=\"b\" href=\"https://e.example\">x</a>"))
        assertNull(read("<a href=\"https://e.example\"><span class=\"b\">x</span></a>"))
        assertNull(read("<a class=\"c\" href=\"https://e.example\">x</a>"))
    }

    @Test
    fun aNewslettersLinksAndButtonsKeepTheirText() {
        // An icon glyph, a clearfix, and a white label on a colored button or a picture.
        val sheet =
            "<style>.i::after{content:'\\e600'} .f::after{content:''} .btn{background:#0066cc;color:#fff} " +
                "body{background-color:#111;color:#eee} .w{color:#fff}</style>"
        val links =
            "<a class=\"i f\" href=\"https://e.example/1\">Read more</a>" +
                "<a class=\"btn\" href=\"https://e.example/2\">Buy now</a>" +
                "<table><tr><td bgcolor=\"333333\"><a style=\"color:#ffffff\" href=\"https://e.example/3\">Shop</a>" +
                "</td></tr></table>" +
                "<div style=\"background-image:url(x.png)\"><a class=\"w\" " +
                "href=\"https://e.example/4\">Look</a></div>" +
                "<p class=\"w\">White on the dark page <a href=\"https://e.example/5\">Account</a></p>"
        assertEquals(listOf("Read more", "Buy now", "Shop", "Look", "Account"), texts("$sheet$links"))
    }

    @Test
    fun aLinkEndsWhereABrowserEndsIt() {
        assertEquals(
            listOf("one", "two"),
            texts("<a href=\"https://e.example\">one<a href=\"https://f.example\">two</a>"),
        )
        assertEquals(listOf("one"), texts("<table><tr><td><a href=\"https://e.example\">one</td><td>two</td></table>"))
        val button = "<table><tr><td>one</td></tr></table>two"
        assertEquals("one  two".filterNot { it == ' ' }, textOf(button)?.filterNot { it == ' ' })
        assertEquals(listOf("one"), texts("<a href=\"https://e.example\">one"))
    }

    @Test
    fun aLongPageOfOpenLinksReadsInOnePass() {
        val html = "<a href=\"https://e.example\">x<td>&#".repeat(20_000)
        assertEquals(20_000, withLinkMarks(html, key).texts.size)
    }

    @Test
    fun onlyWebLinksCountAsWeb() {
        assertTrue(HtmlLink("HTTPS://e.example", "").isWeb)
        assertFalse(HtmlLink("mailto:a@b.example", "").isWeb)
    }
}
