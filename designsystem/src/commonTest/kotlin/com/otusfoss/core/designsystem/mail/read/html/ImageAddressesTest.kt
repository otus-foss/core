package com.otusfoss.core.designsystem.mail.read.html

import kotlin.test.Test
import kotlin.test.assertEquals

/** The image addresses a shown page names, which key its images' states. */
class ImageAddressesTest {
    @Test
    fun srcComesFirstThenTheFirstSrcsetCandidate() {
        val html =
            "<img src=\" https://a.example/p.png?x=1&amp;y=2 \">" +
                "<img srcset=\"  ,https://b.example/1x.png\t1x, https://b.example/2x.png 2x\">" +
                "<img srcset=\"https://c.example/only.png,\">" +
                "<img src=\"\" srcset=\"https://d.example/d.png\n2x\">"
        assertEquals(
            listOf(
                "https://a.example/p.png?x=1&y=2",
                "https://b.example/1x.png",
                "https://c.example/only.png",
                "https://d.example/d.png",
            ),
            shownImageAddresses(html),
        )
    }

    @Test
    fun theFirstOfARepeatedAttributeWinsAndEachAddressCountsOnce() {
        val html =
            "<img src=\"https://a.example/1.png\" src=\"https://a.example/2.png\">" +
                "<img src=https://a.example/1.png>"
        assertEquals(listOf("https://a.example/1.png"), shownImageAddresses(html))
    }

    @Test
    fun onlyRealImageTagsWithWebAddressesCount() {
        val html =
            "<!-- <img src=\"https://hidden.example/c.png\"> --><p title=\"<img src='https://t.example/a'>\">" +
                "<img-x src=\"https://custom.example/e.png\"><style>img{}</style>" +
                "<img src=\"data:image/png;base64,AA\"><img src=\"cid:logo\">" +
                "<img src=\"http://h.example/i.png\"><IMG SRC=//p.example/r.png>"
        assertEquals(listOf("http://h.example/i.png", "//p.example/r.png"), shownImageAddresses(html))
    }

    @Test
    fun aShownQuoteCountsAndAFrameFallbackToo() {
        val quote = HtmlQuote("Ada", "A", "10 Oct", "<p>Earlier <img src=\"https://q.example/q.png\">")
        val html = "<p>Hi<iframe><img src=\"https://f.example/f.png\"></iframe>"
        assertEquals(listOf("https://f.example/f.png"), shownImageAddresses(html))
        assertEquals(listOf("https://f.example/f.png", "https://q.example/q.png"), shownImageAddresses(html, quote))
    }
}
