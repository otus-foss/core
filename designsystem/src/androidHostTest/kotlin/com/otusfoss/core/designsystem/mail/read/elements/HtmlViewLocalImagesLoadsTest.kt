package com.otusfoss.core.designsystem.mail.read.elements

import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.otusfoss.core.designsystem.mail.read.html.LocalImage
import com.otusfoss.core.designsystem.mail.read.html.LocalImageState
import com.otusfoss.core.designsystem.mail.read.html.LocalImages
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * How [HtmlView] serves images from the device: with every network load blocked, through its own
 * scheme, and building the page again only when the images' states change. Robolectric's web view
 * renders nothing, so this asks the view's client directly, as WebView would.
 */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [RecordingWebView::class])
class HtmlViewLocalImagesLoadsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val reads = mutableListOf<String>()
    private val png = byteArrayOf(1, 2, 3)
    private val read: suspend (String) -> LocalImage? = { address ->
        reads += address
        when (address) {
            CACHED -> LocalImage(png, "image/png")
            SVG -> LocalImage(png, "image/svg+xml")
            EMPTY -> LocalImage(ByteArray(0), "image/png")
            else -> null
        }
    }
    private val cached = listOf(CACHED, SVG, EMPTY).associateWith { LocalImageState.Cached }
    private val images = mutableStateOf(LocalImages(cached, read))

    @Before
    fun reset() = RecordingWebView.loads.clear()

    private fun show() {
        compose.setContent {
            OtusTheme {
                HtmlView(HTML, loadRemote = true, {}, Modifier.fillMaxSize(), localImages = images.value)
            }
        }
        compose.waitUntil(WAIT_MILLIS) { RecordingWebView.loads.isNotEmpty() }
        compose.waitForIdle()
    }

    @Test
    fun aCachedImageIsServedThroughItsSchemeWithTheNetworkBlocked() {
        show()
        val view = webView()
        assertTrue("Network loads stay blocked", view.settings.blockNetworkLoads)
        assertEquals("WebView keeps no copy of its own", WebSettings.LOAD_NO_CACHE, view.settings.cacheMode)
        val url = Regex("otus-image://[0-9a-f]+/0").find(RecordingWebView.loads.single())!!.value
        val client = shadowOf(view).webViewClient
        val response = client.shouldInterceptRequest(view, request(url))!!
        assertEquals("image/png", response.mimeType)
        assertEquals("nosniff", response.responseHeaders["X-Content-Type-Options"])
        assertEquals("no-store", response.responseHeaders["Cache-Control"])
        assertArrayEquals(png, response.data.readBytes())
        assertEquals(listOf(CACHED), reads)

        val refused =
            listOf(
                url.dropLast(1) + "1",
                url.dropLast(1) + "2",
                url.dropLast(1) + "9",
                "otus-image://0123/0",
                CACHED,
                "http://a.example/p.png",
                "file:///etc/hosts",
                "content://contacts/1",
                "intent://scan",
            )
        refused.forEach {
            val refusal = client.shouldInterceptRequest(view, request(it))!!
            assertEquals(it, 403, refusal.statusCode)
            assertEquals(it, "no-store", refusal.responseHeaders["Cache-Control"])
        }
        listOf(DATA, "about:blank", "blob:null/1").forEach {
            assertNull("$it loads as usual", client.shouldInterceptRequest(view, request(it)))
        }
        assertEquals("Only cached images were read", listOf(CACHED, SVG, EMPTY), reads)
    }

    @Test
    fun onlyAChangeOfStatesBuildsThePageAgain() {
        show()
        images.value = LocalImages(cached) { null }
        settle()
        assertEquals("A new reader alone keeps the page", 1, RecordingWebView.loads.size)

        images.value = LocalImages(cached + (QUEUED to LocalImageState.Cached), read)
        settle()
        assertEquals("A new state builds the page again", 2, RecordingWebView.loads.size)
        assertTrue("The image that arrived loads", "/3\"" in RecordingWebView.loads.last())
    }

    /** Lets the clock and real time pass, since a page is built off the main thread. */
    private fun settle() {
        repeat(SETTLE_ROUNDS) {
            compose.mainClock.advanceTimeBy(ROUND_MILLIS)
            compose.waitForIdle()
            Thread.sleep(ROUND_SLEEP_MILLIS)
        }
        compose.waitForIdle()
    }

    private fun webView(): WebView =
        compose.activity.window.decorView
            .findWebView()!!

    private fun View.findWebView(): WebView? =
        this as? WebView ?: (this as? ViewGroup)?.let { group ->
            (0 until group.childCount).firstNotNullOfOrNull { group.getChildAt(it).findWebView() }
        }

    private fun request(url: String): WebResourceRequest =
        object : WebResourceRequest {
            override fun getUrl(): Uri = Uri.parse(url)

            override fun isForMainFrame(): Boolean = false

            override fun isRedirect(): Boolean = false

            override fun hasGesture(): Boolean = false

            override fun getMethod(): String = "GET"

            override fun getRequestHeaders(): Map<String, String> = emptyMap()
        }

    private companion object {
        const val CACHED = "https://a.example/p.png"
        const val QUEUED = "https://b.example/q.png"
        const val DATA = "data:image/png;base64,AA"
        const val SVG = "https://c.example/s.svg"
        const val EMPTY = "https://c.example/e.png"
        const val HTML =
            "<img src=\"$CACHED\"><img src=\"$QUEUED\"><img src=\"$DATA\">" +
                "<img src=\"$SVG\"><img src=\"$EMPTY\">"
        const val WAIT_MILLIS = 5_000L
        const val SETTLE_ROUNDS = 12
        const val ROUND_MILLIS = 100L
        const val ROUND_SLEEP_MILLIS = 25L
    }
}
