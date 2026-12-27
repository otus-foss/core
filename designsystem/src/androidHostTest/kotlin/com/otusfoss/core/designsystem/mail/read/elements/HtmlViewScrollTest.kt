package com.otusfoss.core.designsystem.mail.read.elements

import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Where [HtmlView]'s page is scrolled to as it loads, and what happens when its drawing process ends. */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [RecordingWebView::class])
class HtmlViewScrollTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val scroll = HtmlScroll()
    private var html by mutableStateOf("<p>Hello</p>")

    @Before
    fun show() {
        RecordingWebView.loads.clear()
        RecordingWebView.destroyed = 0
        compose.setContent {
            OtusTheme {
                HtmlView(
                    html,
                    loadRemote = false,
                    {},
                    Modifier.fillMaxSize(),
                    scroll = scroll,
                )
            }
        }
        awaitLoads(1)
    }

    /** Waits for the page's [count]th load, which is built off the main thread. */
    private fun awaitLoads(count: Int) {
        compose.waitForIdle()
        compose.waitUntil(WAIT_MILLIS) { RecordingWebView.loads.size >= count }
        compose.waitForIdle()
    }

    private fun webView(): WebView? = compose.activity.findViewById<View>(android.R.id.content).webView()

    private fun View.webView(): WebView? =
        this as? WebView
            ?: (this as? ViewGroup)?.let { group ->
                (0 until group.childCount).firstNotNullOfOrNull { group.getChildAt(it).webView() }
            }

    /** Ends the load of the page on screen, which then settles one frame later. */
    private fun finishLoad() {
        compose.runOnUiThread { checkNotNull(webView()).let { it.webViewClient.onPageFinished(it, null) } }
        compose.waitForIdle()
    }

    @Test
    fun aPageScrolledBeforeItFinishedLoadingSaysWhereItIs() {
        compose.runOnUiThread { checkNotNull(webView()).scrollTo(0, SCROLLED) }

        compose.runOnIdle { assertEquals(SCROLLED.toFloat(), scroll.offset) }
    }

    @Test
    fun aNewPageOfTheSameMessageOpensWhereTheLastOneWas() {
        finishLoad()
        compose.runOnUiThread { checkNotNull(webView()).scrollTo(0, SCROLLED) }

        html = "<p>Hello</p><img src=\"data:image/png;base64,\">"
        awaitLoads(2)
        finishLoad()

        compose.runOnIdle {
            assertEquals(SCROLLED, checkNotNull(webView()).scrollY)
            assertEquals(SCROLLED.toFloat(), scroll.offset)
        }
    }

    @Test
    fun aViewWhoseDrawingProcessEndedLeavesAndTheAppStays() {
        compose.runOnUiThread {
            val view = checkNotNull(webView())
            // The view's client copes without reading the detail, which only the system can make.
            assertTrue(view.webViewClient.onRenderProcessGone(view, null))
        }

        compose.runOnIdle {
            assertNull(webView())
            assertEquals(1, RecordingWebView.destroyed)
        }
    }

    private companion object {
        const val WAIT_MILLIS = 5_000L
        const val SCROLLED = 300
    }
}
