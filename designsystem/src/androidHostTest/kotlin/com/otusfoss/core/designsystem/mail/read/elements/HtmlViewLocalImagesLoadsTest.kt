package com.otusfoss.core.designsystem.mail.read.elements

import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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
        LocalImage(png, "image/png").takeIf { address == CACHED }
    }
    private val images = mutableStateOf(LocalImages(mapOf(CACHED to LocalImageState.Cached), read))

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
        val url = Regex("otus-image://[0-9a-f]+/0").find(RecordingWebView.loads.single())!!.value
        val client = shadowOf(view).webViewClient
        val response = client.shouldInterceptRequest(view, request(url))!!
        assertEquals("image/png", response.mimeType)
        assertArrayEquals(png, response.data.readBytes())
        assertEquals(listOf(CACHED), reads)

        listOf("otus-image://0123/0", url.dropLast(1) + "1", CACHED, "http://a.example/p.png").forEach {
            assertEquals(it, 403, client.shouldInterceptRequest(view, request(it))!!.statusCode)
        }
        assertNull("The page's own data images load as usual", client.shouldInterceptRequest(view, request(DATA)))
        assertEquals("Only the cached image was read", listOf(CACHED), reads)
    }

    @Test
    fun onlyAChangeOfStatesBuildsThePageAgain() {
        show()
        images.value = LocalImages(mapOf(CACHED to LocalImageState.Cached)) { null }
        settle()
        assertEquals("A new reader alone keeps the page", 1, RecordingWebView.loads.size)

        images.value = LocalImages(mapOf(CACHED to LocalImageState.Cached, QUEUED to LocalImageState.Cached), read)
        settle()
        assertEquals("A new state builds the page again", 2, RecordingWebView.loads.size)
        assertTrue("The image that arrived loads", "/1\"" in RecordingWebView.loads.last())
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
        const val HTML = "<img src=\"$CACHED\"><img src=\"$QUEUED\"><img src=\"$DATA\">"
        const val WAIT_MILLIS = 5_000L
        const val SETTLE_ROUNDS = 12
        const val ROUND_MILLIS = 100L
        const val ROUND_SLEEP_MILLIS = 25L
    }
}
