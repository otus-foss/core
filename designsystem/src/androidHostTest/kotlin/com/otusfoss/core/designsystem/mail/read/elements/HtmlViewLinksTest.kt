package com.otusfoss.core.designsystem.mail.read.elements

import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebView.HitTestResult
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.otusfoss.core.designsystem.mail.read.html.HtmlLink
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** What a tap and a hold on a link in [HtmlView] report. */
@RunWith(RobolectricTestRunner::class)
class HtmlViewLinksTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val opened = mutableListOf<HtmlLink>()
    private val held = mutableListOf<HtmlLink>()

    private fun show(preview: Boolean = false): WebView {
        compose.setContent {
            OtusTheme {
                HtmlView(
                    HTML,
                    loadRemote = false,
                    { opened += it },
                    Modifier.fillMaxSize(),
                    onHoldLink = { held += it },
                    preview = preview,
                )
            }
        }
        compose.waitUntil(WAIT_MILLIS) {
            compose.activity.window.decorView
                .webView() != null
        }
        return checkNotNull(
            compose.activity.window.decorView
                .webView(),
        )
    }

    /** The address the page's link carries, as the web view reports it. */
    private fun WebView.linkAddress(): String =
        checkNotNull(LINK.find(shadowOf(this).lastLoadDataWithBaseURL.data)).groupValues[1]

    private fun WebView.holding(
        type: Int,
        extra: String,
    ): Boolean {
        val result =
            HitTestResult::class.java
                .getDeclaredConstructor()
                .apply { isAccessible = true }
                .newInstance()
        HitTestResult::class.java.getDeclaredMethod("setType", Int::class.java).invoke(result, type)
        HitTestResult::class.java.getDeclaredMethod("setExtra", String::class.java).invoke(result, extra)
        shadowOf(this).setHitTestResult(result)
        return shadowOf(this).onLongClickListener.onLongClick(this)
    }

    @Test
    fun aTapReportsTheAddressWithoutItsMarkAndTheText() {
        val view = show()
        view.webViewClient.shouldOverrideUrlLoading(view, TappedLink(view.linkAddress()))
        assertEquals(listOf(HtmlLink("https://evil.example/login", "companya.example")), opened)
    }

    @Test
    fun aHoldReportsWebLinksOnly() {
        val view = show()
        assertTrue(view.holding(HitTestResult.SRC_ANCHOR_TYPE, view.linkAddress()))
        assertEquals(listOf(HtmlLink("https://evil.example/login", "companya.example")), held)
        assertFalse("Text still selects", view.holding(HitTestResult.UNKNOWN_TYPE, ""))
        assertFalse(view.holding(HitTestResult.EMAIL_TYPE, "a@b.example"))
        assertFalse(view.holding(HitTestResult.SRC_ANCHOR_TYPE, "otus-images:show?k=1"))
        assertEquals(1, held.size)
        assertTrue(opened.isEmpty())
    }

    @Test
    fun aHoldOnAPreviewNeitherReportsALinkNorSelectsText() {
        val view = show(preview = true)
        assertTrue(view.holding(HitTestResult.SRC_ANCHOR_TYPE, view.linkAddress()))
        assertTrue("Nothing selects", view.holding(HitTestResult.UNKNOWN_TYPE, ""))
        assertTrue(held.isEmpty())
    }

    private class TappedLink(
        private val url: String,
    ) : WebResourceRequest {
        override fun getUrl(): Uri = Uri.parse(url)

        override fun isForMainFrame() = true

        override fun isRedirect() = false

        override fun hasGesture() = true

        override fun getMethod() = "GET"

        override fun getRequestHeaders() = emptyMap<String, String>()
    }

    private companion object {
        const val WAIT_MILLIS = 5_000L
        const val HTML = "<p>Sign in: <a href=\"https://evil.example/login\">companya.example</a></p>"
        val LINK = Regex("<a href=\"([^\"]+)\"")
    }
}

private fun View.webView(): WebView? =
    when (this) {
        is WebView -> this
        is ViewGroup -> (0 until childCount).firstNotNullOfOrNull { getChildAt(it).webView() }
        else -> null
    }
