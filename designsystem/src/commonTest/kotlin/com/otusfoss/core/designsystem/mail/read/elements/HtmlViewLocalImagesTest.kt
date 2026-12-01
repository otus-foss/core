package com.otusfoss.core.designsystem.mail.read.elements

import com.otusfoss.core.designsystem.mail.read.html.LocalImageState
import com.otusfoss.core.designsystem.mail.read.html.LocalImageState.Cached
import com.otusfoss.core.designsystem.mail.read.html.LocalImageState.Failed
import com.otusfoss.core.designsystem.mail.read.html.LocalImageState.NotQueued
import com.otusfoss.core.designsystem.mail.read.html.LocalImageState.Queued
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import com.otusfoss.core.designsystem.mail.read.html.newRenderKey
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** [HtmlView]'s page when it shows remote images from the device. */
class HtmlViewLocalImagesTest {
    private val key = RenderKey("k1")

    @Test
    fun aCachedImageLoadsFromTheDeviceUnderThisRendersKey() {
        val html =
            "<img alt='A \"logo\"' src=\"https://a.example/p.png?x=1&amp;y=2\" width=\"40\">" +
                "<IMG SRC=https://b.example/q.png><img src=\"https://a.example/p.png?x=1&amp;y=2\">"
        val states = mapOf("https://a.example/p.png?x=1&y=2" to Cached, "https://b.example/q.png" to Cached)
        val page = render(html, states)
        assertContains(page.document, "<img src=\"otus-image://k1/0\" alt=\"A &quot;logo&quot;\" width=\"40\">")
        assertContains(page.document, "<img src=\"otus-image://k1/1\">")
        assertEquals(2, Regex("otus-image://k1/0").findAll(page.document).count(), "One address, one index")
        assertEquals(listOf("https://a.example/p.png?x=1&y=2", "https://b.example/q.png"), page.imageAddresses)
        assertFalse("a.example" in page.document || "b.example" in page.document)
        assertTrue(page.localImages)
        assertFalse(page.loadRemote)
    }

    @Test
    fun alternatesCannotLoadAnotherAddress() {
        val html =
            "<picture><SOURCE srcset=\"https://t.example/wide.png\" media=\"(min-width:1px)\">" +
                "<img src=\"https://a.example/p.png\" srcset=\"https://t.example/2x.png 2x\" sizes=\"50vw\">" +
                "</picture>" +
                "<img srcset=\"https://c.example/only.png 1x, https://t.example/2x.png 2x\">" +
                "<img src=\"data:image/png;base64,AA\" srcset=\"https://t.example/d.png\">"
        val states = mapOf("https://a.example/p.png" to Cached, "https://c.example/only.png" to Cached)
        val document = render(html, states).document
        assertFalse("<source" in document.lowercase())
        assertContains(document, "<otus-inert-source srcset=")
        assertFalse(Regex("(?i)<img[^>]*(srcset|sizes)=").containsMatchIn(document))
        assertContains(document, "<img src=\"otus-image://k1/0\">")
        assertContains(document, "<img src=\"otus-image://k1/1\">")
        assertContains(document, "<img src=\"data:image/png;base64,AA\">")
    }

    @Test
    fun queuedFailedAndUnqueuedImagesGetTheirOwnPlaceholders() {
        val html =
            "<img src=\"https://q.example/a.png\" width=\"320\" height=\"80\">" +
                "<img src=\"https://f.example/b.png\"><img src=\"https://n.example/c.png\"><img src=\"http://h.example/d\">"
        val states = mapOf("https://q.example/a.png" to Queued, "https://f.example/b.png" to Failed)
        val document = render(html, states, placeholders = true).document
        assertContains(
            document,
            "<span role=\"img\" class=\"otus-k1-queued\" " +
                "style=\"width:320px;max-width:100%;aspect-ratio:320/80;height:auto\" " +
                "aria-label=\"Image downloading\">Image downloading</span>",
        )
        assertContains(
            document,
            "<a href=\"otus-images:show?k=k1\" class=\"otus-k1-failed\" style=\"width:100%;height:120px\" " +
                "aria-label=\"Image unavailable\">Image unavailable</a>",
        )
        assertEquals(2, Regex("class=\"otus-k1-blocked\"").findAll(document).count(), "Unqueued and http images")
        listOf(".otus-k1-queued{", ".otus-k1-failed{", ".otus-k1-blocked{").forEach { assertContains(document, it) }
        assertContains(document, ".otus-k1-queued{border:2px dotted ")
        assertContains(document, ".otus-k1-failed{border:2px solid ")
        assertFalse(".example" in document.substringAfter("</style>"))
    }

    @Test
    fun aPlaceholderKeepsTheAltAndATinyOneWritesNothing() {
        val html =
            "<img alt='A \"chart\"' src=\"https://q.example/a.png\">" +
                "<img src=\"https://q.example/p.gif\" width=\"1\" height=\"1\">"
        val document =
            render(
                html,
                mapOf("https://q.example/a.png" to Queued, "https://q.example/p.gif" to Failed),
            ).document
        assertContains(document, "aria-label=\"Image downloading: A &quot;chart&quot;\">Image downloading</span>")
        assertContains(document, "class=\"otus-k1-failed otus-k1-tiny\"")
        assertContains(document, "aria-label=\"Image unavailable\"></a>")
        assertContains(document, ".otus-k1-tiny::before{display:none!important}")
    }

    @Test
    fun withoutPlaceholderTapsTheStatesStillShowButLinkNowhere() {
        val html = "<img src=\"https://q.example/a.png\"><img src=\"https://n.example/c.png\">"
        val document = render(html, mapOf("https://q.example/a.png" to Queued), placeholders = false).document
        assertContains(document, "<span role=\"img\" class=\"otus-k1-queued\"")
        assertContains(document, "aria-label=\"Image downloading\">Image downloading</span>")
        assertFalse("otus-images:show" in document)
        // An unqueued image stays as it is, blocked.
        assertContains(document, "<img src=\"https://n.example/c.png\">")
    }

    @Test
    fun thePolicyAllowsOnlyTheDeviceSchemeWhateverLoadRemoteSays() {
        listOf(true, false).forEach { loadRemote ->
            val page = render("<p>Hi</p>", mapOf("https://a.example/p.png" to NotQueued), loadRemote = loadRemote)
            val policy = page.document.substringAfter("content=\"").substringBefore('"')
            assertEquals(
                "default-src 'none'; img-src data: otus-image:; style-src 'unsafe-inline'; font-src data:; " +
                    "form-action 'none'",
                policy,
            )
            assertFalse(page.loadRemote)
        }
    }

    @Test
    fun connectionHintsStayInert() {
        val html = "<link rel=preconnect href=https://u1.tracker.example><LINK rel=dns-prefetch href=//t.example>"
        val document = render(html, emptyMap()).document
        assertContains(document, "<meta http-equiv=\"x-dns-prefetch-control\" content=\"off\">")
        assertFalse("<link" in document.lowercase())
    }

    @Test
    fun anImageAddressTheMessageWritesItselfServesNothing() {
        val html = "<img src=\"otus-image://k2/0\"><img src=\"https://a.example/p.png\">"
        val page = render(html, mapOf("https://a.example/p.png" to Cached))
        assertContains(page.document, "<img src=\"otus-image://k2/0\">")
        assertEquals("https://a.example/p.png", localImageAddress(page, key, "otus-image://k1/0"))
        listOf(
            "otus-image://k2/0",
            "otus-image://k1/1",
            "otus-image://k1/00",
            "otus-image://k1/-1",
            "otus-image://k1/0?x",
            "otus-image://k1/",
            "OTUS-IMAGE://k1/0",
            "https://a.example/p.png",
        ).forEach { assertNull(localImageAddress(page, key, it), it) }
        assertTrue(newRenderKey().imageUrl(0) != newRenderKey().imageUrl(0))
    }

    @Test
    fun withoutLocalImagesNothingChanges() {
        val html = "<img src=\"https://a.example/p.png\" srcset=\"https://a.example/2x.png 2x\">"
        val page = sandboxedPage(html, loadRemote = false, OtusPalette.Otus, key, PageParts(placeholders = false))
        assertTrue(page.document.endsWith(html))
        assertFalse(page.localImages)
        assertFalse("otus-image:" in page.document)
    }

    private fun render(
        html: String,
        states: Map<String, LocalImageState>,
        placeholders: Boolean = true,
        loadRemote: Boolean = false,
    ): SandboxedPage =
        sandboxedPage(html, loadRemote, OtusPalette.Otus, key, PageParts(placeholders, localImages = states))
}
