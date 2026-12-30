package com.otusfoss.core.designsystem.mail.read.elements

import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.SizedWindow
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowWebView

/**
 * How often [HtmlView] loads its page, where a new one opens, how far its view reaches below its
 * box, and how often [HtmlViewWarmUp] starts the web engine.
 */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [RecordingWebView::class])
class HtmlViewLoadsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun reset() {
        RecordingWebView.loads.clear()
        RecordingWebView.paints.clear()
        RecordingWebView.destroyed = 0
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

    @Test
    fun insetsMeasuredFrameByFrameLoadThePageOnce() {
        compose.setContent {
            OtusTheme {
                var top by remember { mutableIntStateOf(0) }
                LaunchedEffect(Unit) {
                    repeat(MEASURED_FRAMES) {
                        withFrameNanos {}
                        top += STEP
                    }
                }
                HtmlView(
                    "<p>Hello</p>",
                    loadRemote = false,
                    {},
                    Modifier.fillMaxSize(),
                    insets = PaddingValues(top = top.dp),
                )
            }
        }
        compose.waitUntil(WAIT_MILLIS) { RecordingWebView.loads.isNotEmpty() }
        settle()

        assertEquals("Loads of the page", 1, RecordingWebView.loads.size)
        val room = "height:${MEASURED_FRAMES * STEP}px"
        assertTrue("The page leaves the room that stayed", room in RecordingWebView.loads.single())
    }

    /** Shows a page with [bottom] dp of room floating under it, and waits for its load. */
    private fun showUnder(bottom: () -> Int) {
        compose.setContent {
            OtusTheme {
                val insets = PaddingValues(bottom = bottom().dp)
                HtmlView("<p>Hello</p>", loadRemote = false, {}, Modifier.fillMaxSize(), insets = insets)
            }
        }
        compose.waitUntil(WAIT_MILLIS) { RecordingWebView.loads.isNotEmpty() }
        settle()
    }

    /** How far the web view reaches below the screen it fills, in pixels. */
    private fun reach(): Int {
        val screen = compose.activity.findViewById<View>(android.R.id.content)
        // Robolectric's web view is measured but never laid out, so only its measured height says how tall it is.
        return checkNotNull(screen.webView()).measuredHeight - screen.height
    }

    private fun View.webView(): WebView? =
        this as? WebView
            ?: (this as? ViewGroup)?.let { group ->
                (0 until group.childCount).firstNotNullOfOrNull { group.getChildAt(it).webView() }
            }

    @Test
    fun roomUnderThePageChangingLaterNeverLoadsItAgain() {
        var bottom by mutableIntStateOf(STEP)
        showUnder { bottom }
        val density = compose.density.density

        // A strip under the page opens, grows, and closes.
        listOf(STRIP, TALL_STRIP, STEP).forEach { next ->
            compose.runOnUiThread { bottom = next }
            settle()
            // The view reaches below the screen by the room nothing floats in, so the page ends above what does.
            assertEquals("Reach under $next dp", ((documentRoomBelow - next) * density).toInt(), reach())
        }

        assertEquals("Loads of the page", 1, RecordingWebView.loads.size)
        assertTrue("The page keeps its room", "height:${documentRoomBelow}px" in RecordingWebView.loads.single())
    }

    @Test
    fun aZoomedOutPageStillEndsAboveWhatFloatsUnderIt() {
        showUnder { STRIP }

        compose.runOnUiThread {
            val view = checkNotNull(compose.activity.findViewById<View>(android.R.id.content).webView())
            view.webViewClient.onScaleChanged(view, compose.density.density, ZOOMED_OUT)
        }
        settle()

        // The document's room is now drawn at the zoomed scale, and the view reaches down by that much less.
        val room = documentRoomBelow * ZOOMED_OUT - STRIP * compose.density.density
        assertEquals("Reach of a zoomed page", room.toInt(), reach())
    }

    @Test
    fun aPageLoadedAgainAfterAZoomStartsAtItsOwnScale() {
        var loadRemote by mutableStateOf(false)
        compose.setContent { OtusTheme { HtmlView("<p>Hello</p>", loadRemote, {}, Modifier.fillMaxSize()) } }
        compose.waitUntil(WAIT_MILLIS) { RecordingWebView.loads.isNotEmpty() }
        settle()
        val density = compose.density.density
        val first = checkNotNull(compose.activity.findViewById<View>(android.R.id.content).webView())
        compose.runOnUiThread { first.webViewClient.onScaleChanged(first, density, ZOOMED_OUT) }
        settle()

        compose.runOnUiThread { loadRemote = true }
        settle()
        assertEquals("Reach of the new page", (documentRoomBelow * density).toInt(), reach())
    }

    /** The web view on screen, once it has laid its page out. */
    private fun laidOut(): WebView {
        settle()
        val view = checkNotNull(compose.activity.findViewById<View>(android.R.id.content).webView())
        compose.runOnUiThread { view.webViewClient.onPageFinished(view, null) }
        settle()
        return view
    }

    @Test
    fun aNewPageOpensAtTheLastPlaceOnlyAtTheSameWidth() {
        val window = SizedWindow()
        var loadRemote by mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalWindowInfo provides window) {
                OtusTheme { HtmlView("<p>Hello</p>", loadRemote, {}, Modifier.fillMaxSize()) }
            }
        }
        compose.waitUntil(WAIT_MILLIS) { RecordingWebView.loads.isNotEmpty() }
        val first = laidOut()
        compose.runOnUiThread { first.scrollTo(0, SCROLLED) }

        compose.runOnUiThread { loadRemote = true }
        assertEquals("Place after an image arrives", SCROLLED, laidOut().scrollY)

        compose.runOnUiThread {
            window.containerSize = IntSize(2400, 1080)
            loadRemote = false
        }
        assertEquals("Place after a turn", 0, laidOut().scrollY)
    }

    @Test
    fun aWidePageZoomedOutToFitKeepsItsRoomAsTallOnScreen() {
        assertEquals(documentRoomBelow * 3f, roomOnScreen(pageWidths = 1f, scale = 3f), 0.01f)
        assertEquals(documentRoomBelow * 3f, roomOnScreen(pageWidths = 2f, scale = 1.5f), 0.01f)
    }

    @Test
    fun aNewBodyImageSettingOrThemeStillLoadsThePageAgain() {
        var html by mutableStateOf("<p>Hello</p>")
        var loadRemote by mutableStateOf(false)
        var palette by mutableStateOf(OtusPalette.Otus)
        compose.setContent { OtusTheme(palette) { HtmlView(html, loadRemote, {}, Modifier.fillMaxSize()) } }
        compose.waitUntil(WAIT_MILLIS) { RecordingWebView.loads.isNotEmpty() }
        settle()

        val changes =
            listOf({ html = "<p>Bye</p>" }, { loadRemote = true }, { palette = palette.copy(isLight = true) })
        changes.forEachIndexed { index, change ->
            compose.runOnUiThread(change)
            settle()
            assertEquals("Loads after change ${index + 1}", index + 2, RecordingWebView.loads.size)
        }
    }

    @Test
    fun onlyAViewStillShownReportsThatItsPageHasDrawn() {
        var loadRemote by mutableStateOf(false)
        var shown = 0
        compose.setContent {
            OtusTheme { HtmlView("<p>Hello</p>", loadRemote, {}, Modifier.fillMaxSize(), onShown = { shown++ }) }
        }
        compose.waitUntil(WAIT_MILLIS) { RecordingWebView.loads.isNotEmpty() }
        settle()
        compose.runOnUiThread { loadRemote = true }
        settle()
        val (released, current) = RecordingWebView.paints

        compose.runOnUiThread { released.run() }
        assertEquals("Reports after the released view's", 0, shown)
        compose.runOnUiThread { current.run() }
        assertEquals("Reports after the shown view's", 1, shown)
    }

    @Test
    fun theWarmUpStartsTheEngineOnceHoweverOftenItIsComposed() {
        compose.setContent {
            HtmlViewWarmUp()
            HtmlViewWarmUp()
        }
        settle()

        assertEquals("Web views made and let go", 1, RecordingWebView.destroyed)
        assertEquals("The warm-up loads no page", emptyList<String>(), RecordingWebView.loads)
    }

    private companion object {
        const val WAIT_MILLIS = 5_000L
        const val MEASURED_FRAMES = 3
        const val STEP = 10
        const val STRIP = 140
        const val TALL_STRIP = 220
        const val ZOOMED_OUT = 1.25f
        const val SCROLLED = 500
        const val SETTLE_ROUNDS = 12
        const val ROUND_MILLIS = 100L
        const val ROUND_SLEEP_MILLIS = 25L
    }
}

/** A web view that keeps every document it was told to load and every wait for a paint, and counts destroyed views. */
@Implements(WebView::class)
class RecordingWebView : ShadowWebView() {
    @Implementation
    override fun loadDataWithBaseURL(
        baseUrl: String?,
        data: String?,
        mimeType: String?,
        encoding: String?,
        historyUrl: String?,
    ) {
        loads += data.orEmpty()
        super.loadDataWithBaseURL(baseUrl, data, mimeType, encoding, historyUrl)
    }

    @Implementation
    fun postVisualStateCallback(
        requestId: Long,
        callback: WebView.VisualStateCallback,
    ) {
        paints += Runnable { callback.onComplete(requestId) }
    }

    @Implementation
    override fun destroy() {
        destroyed++
        super.destroy()
    }

    companion object {
        val loads = mutableListOf<String>()
        val paints = mutableListOf<Runnable>()
        var destroyed = 0
    }
}
