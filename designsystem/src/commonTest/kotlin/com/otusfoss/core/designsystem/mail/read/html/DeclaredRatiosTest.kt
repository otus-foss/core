package com.otusfoss.core.designsystem.mail.read.html

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DeclaredRatiosTest {
    @Test
    fun anImageWithBothSidesInPixelsKeepsTheirRatio() {
        assertEquals(
            "<p><img src=\"cid:spacer\" width=\"600\" height=\"20\" style=\"aspect-ratio:600/20\"></p>",
            withDeclaredRatios("<p><img src=\"cid:spacer\" width=\"600\" height=\"20\"></p>"),
        )
    }

    @Test
    fun theMailsOwnStyleComesAfterTheRatio() {
        assertEquals(
            "<img src=\"a.png\" width=\"200\" height=\"50\" style=\"aspect-ratio:200/50;border:0\">",
            withDeclaredRatios("<img src=\"a.png\" width=200 height=50 style=\"border:0\">"),
        )
    }

    @Test
    fun imagesWithoutTwoPixelSidesStayAsTheyAre() {
        val html =
            "<img src=a.png><img src=b.png width=200><img src=c.png width=\"50%\" height=\"40\">" +
                "<img src=d.png width=0 height=0>"
        assertEquals(html, withDeclaredRatios(html))
    }

    @Test
    fun aNameOnlyKotlinCallsWhitespaceCannotEndTheTagEarly() {
        listOf('\u000B', '\u00A0').forEach { space ->
            val html =
                "<img width=1 height=1 alt=\"b\"$space=\"> y='<img src=https://evil.example/t.gif>" +
                    "<a href=https://evil.example>' \"><p>After</p>"
            val rewritten = withDeclaredRatios(html)
            val tags = scanHtml(rewritten).tags.filter { !it.closing }.map { it.name }
            assertEquals(listOf("img", "p"), tags, rewritten)
            assertFalse("evil.example" in rewritten.substringBefore("<p>").substringAfter(" style="), rewritten)
        }
    }

    @Test
    fun aNameThatWouldNotReadBackIsLeftOut() {
        assertEquals(
            "<img src=\"a.png\">",
            startTag(
                "img",
                mapOf(
                    "src" to "a.png",
                    "x>y" to "1",
                    "a=b" to "2",
                    "" to "3",
                ),
            ),
        )
    }

    @Test
    fun theSizesAreReadAsABrowserReadsThem() {
        // Inline style beats the attribute, and the later declaration wins.
        assertEquals(
            "<img width=\"600\" height=\"200\" style=\"aspect-ratio:200/200;width:600px;width:200px\">",
            withDeclaredRatios("<img width=600 height=200 style=\"width:600px;width:200px\">"),
        )
        // The first of two attributes wins, and sizes in another attribute's value do not count.
        listOf(
            "<img width=\"auto\" width=\"600\" height=\"20\">",
            "<img src=a.png alt=\"Banner width=600 height=20\">",
            "<img src=a.png title=\"width:600px;height:20px\">",
        ).forEach { assertEquals(it, withDeclaredRatios(it)) }
        assertEquals(
            "<img src=\"a.png\" width=\" 200 \" height=\"50px\" style=\"aspect-ratio:200/50\">",
            withDeclaredRatios("<IMG SRC=a.png WIDTH=\" 200 \" HEIGHT=50px />"),
        )
    }

    @Test
    fun anImageWhoseStyleSetsItsHeightOrRatioKeepsIt() {
        listOf(
            "<img src=hero.jpg width=600 height=1 style=\"width:100%;height:auto\">",
            "<img src=a.png width=200 height=50 style=\"aspect-ratio:auto\">",
        ).forEach { assertEquals(it, withDeclaredRatios(it)) }
    }

    @Test
    fun aNameWithAQuoteOrAngleBracketCannotEndTheTagEarly() {
        val rewritten = withDeclaredRatios("<img src=\"a.png\" width=\"600\" height=\"20\" =\"a >b\"><p>After</p>")
        assertEquals(listOf("img", "p"), scanHtml(rewritten).tags.filter { !it.closing }.map { it.name }, rewritten)
        // A browser reads `="a` as a name and ends the tag at `a >`, so `b">` was text before too.
        assertEquals(
            "<img src=\"a.png\" width=\"600\" height=\"20\" style=\"aspect-ratio:600/20\">b\"><p>After</p>",
            rewritten,
        )
    }

    @Test
    fun importantIsReadAndALongStyleStaysQuick() {
        assertEquals(
            "<img width=\"200\" height=\"50\" style=\"aspect-ratio:200/50;width:200px !important\">",
            withDeclaredRatios("<img width=200 height=50 style=\"width:200px !important\">"),
        )
        val long = "<img width=2 height=1 style=\"width:" + " ".repeat(200_000) + "1px\">"
        // Quadratic parsing would take minutes on this; the style's width of 1px gives the ratio.
        assertTrue("style=\"aspect-ratio:1/1;width:" in withDeclaredRatios(long))
    }
}
