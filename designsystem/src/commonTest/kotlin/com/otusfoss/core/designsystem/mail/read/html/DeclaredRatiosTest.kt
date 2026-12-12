package com.otusfoss.core.designsystem.mail.read.html

import kotlin.test.Test
import kotlin.test.assertEquals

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
}
