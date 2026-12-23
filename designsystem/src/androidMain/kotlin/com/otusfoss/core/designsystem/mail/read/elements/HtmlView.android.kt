package com.otusfoss.core.designsystem.mail.read.elements

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.view.ContextThemeWrapper
import android.view.MotionEvent
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import com.otusfoss.core.designsystem.mail.read.html.isShowImagesLink
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import kotlin.math.roundToInt

@Composable
internal actual fun SandboxedWebView(
    page: SandboxedPage,
    html: String,
    renderKey: RenderKey,
    callbacks: HtmlViewCallbacks,
    scroll: HtmlScroll,
    modifier: Modifier,
) {
    val palette = OtusColors.palette
    // A new page of the same document opens where the last one was scrolled to, such as when an
    // image it waited for arrives; another document starts at the top.
    val memory = remember(html) { ScrollMemory() }
    key(page) {
        val session = remember { PageSession(restoreY = memory.y) }
        AndroidView(
            factory = { context ->
                val images = LocalImageResponses(page, renderKey, callbacks::readImage).takeIf { page.localImages }
                val links = LinkClient(renderKey, callbacks, images, session, scroll)
                sandboxedWebView(context, page, darken = !palette.isLight, links).apply {
                    scroll.follow(this, page.topSpacer * resources.displayMetrics.density)
                    if (memory.y == 0) scroll.scrolledTo(0f)
                    setOnScrollChangeListener { _, _, y, _, _ ->
                        if (session.ready) {
                            memory.y = y
                            scroll.scrolledTo(y.toFloat())
                        }
                    }
                    loadDataWithBaseURL(null, page.document, "text/html", "utf-8", null)
                }
            },
            modifier = modifier,
            onRelease = { view ->
                session.released = true
                view.setOnScrollChangeListener(null)
                scroll.leave(view)
                view.destroy()
            },
        )
    }
}

/**
 * Sets scripts and file access off even where that is the default, so a platform change cannot
 * turn them on. Safe Browsing, which can send the addresses of remote images to Google, is off,
 * and remote images are fetched with a User-Agent that names neither the device model nor its
 * build. The view gets a light or dark platform theme by [darken], the theme the user
 * picked, because WebView darkens pages only under a dark platform theme, whatever the activity's.
 * A [page] of images from the device keeps none of them in WebView's own cache, which is not
 * encrypted like the device's copy.
 */
private fun sandboxedWebView(
    context: Context,
    page: SandboxedPage,
    darken: Boolean,
    links: LinkClient,
): FittingWebView =
    FittingWebView(ContextThemeWrapper(context, if (darken) THEME_DARK else THEME_LIGHT)).apply {
        setBackgroundColor(Color.TRANSPARENT)
        // A message can draw a sign-in form, which must not get the user's saved logins.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        }
        with(settings) {
            javaScriptEnabled = false
            allowFileAccess = false
            allowContentAccess = false
            blockNetworkLoads = !page.loadRemote
            if (page.localImages) cacheMode = WebSettings.LOAD_NO_CACHE
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            userAgentString = genericUserAgent(userAgentString)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) safeBrowsingEnabled = false
            // On Android 13 and later, a page with its own light colors is darkened under a dark theme.
            // Elsewhere it keeps its white page, which sandboxedHtml gives it.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) isAlgorithmicDarkeningAllowed = darken
        }
        webViewClient = links
    }

/**
 * [default] reduced the way Chrome reduces its own: the device part, such as
 * `(Linux; Android 14; Pixel 8 Build/AP2A; wv)`, becomes `(Linux; Android 10; K; wv)`, and the
 * WebView version keeps only its major number, so an image's host cannot tell the phone model,
 * Android version, or WebView build.
 */
internal fun genericUserAgent(default: String): String =
    CHROME_VERSION.replace(DEVICE.replace(default, "(Linux; Android 10; K; wv)"), "Chrome/$1.0.0.0")

private val DEVICE = Regex("""\(Linux; Android[^)]*\)""")
private val CHROME_VERSION = Regex("""Chrome/(\d+)[\d.]*""")

/** Where an [HtmlView]'s last page of a document was scrolled to, so the next one opens there. */
private class ScrollMemory {
    var y: Int = 0
}

/**
 * One web view's page: the scroll position it opens at, [restoreY], used once; whether it is
 * [ready], laid out and scrolled there, so earlier scroll events do not overwrite the position;
 * and whether its view was [released], after which nothing touches it.
 */
private class PageSession(
    var restoreY: Int,
) {
    var ready: Boolean = false
    var released: Boolean = false
}

/**
 * Keeps every navigation out of the view; a tapped openable link goes to the [callbacks]' link
 * opener, and a tapped image placeholder to their show remote. With [images], the page's requests
 * go to them. Once the page lays out, it scrolls as its [session] says. [scroll] hears of each zoom.
 */
private class LinkClient(
    private val key: RenderKey,
    private val callbacks: HtmlViewCallbacks,
    private val images: LocalImageResponses?,
    private val session: PageSession,
    private val scroll: HtmlScroll,
) : WebViewClient() {
    override fun onScaleChanged(
        view: WebView,
        oldScale: Float,
        newScale: Float,
    ) {
        if (session.released) return
        scroll.zoomedTo(newScale / view.resources.displayMetrics.density)
        // WebView fits a wide page itself or as fitWidth asks, and may report it after the page is ready.
        if (!session.ready || (view as? FittingWebView)?.touched != true) scroll.fitted()
    }

    override fun shouldInterceptRequest(
        view: WebView,
        request: WebResourceRequest,
    ): WebResourceResponse? = images?.respond(request.url.toString())

    override fun shouldOverrideUrlLoading(
        view: WebView,
        request: WebResourceRequest,
    ): Boolean {
        val url = request.url.toString()
        val tapped = request.isForMainFrame && request.hasGesture()
        when {
            tapped && isShowImagesLink(url, key) -> callbacks.showRemote()
            tapped && isOpenableLink(url) -> callbacks.openLink(url)
        }
        return true
    }

    override fun onPageFinished(
        view: WebView,
        url: String?,
    ) {
        // The page lays out after the load ends, so its width is known one frame later.
        val fitting = view as? FittingWebView ?: return
        fitting.post { settle(fitting) }
    }

    /** Fits [view]'s page to its width and scrolls it to where the last page was, once. */
    private fun settle(view: FittingWebView) {
        if (session.released) return
        view.fitWidth()
        view.touched = false
        if (session.restoreY > 0) view.scrollTo(0, session.restoreY)
        session.restoreY = 0
        session.ready = true
    }
}

/**
 * A view that zooms a page wider than itself out until it fits. Mail laid out at a fixed width,
 * such as a 600 px newsletter, would otherwise need sideways scrolling, since the page's viewport
 * is the view's width.
 */
private class FittingWebView(
    context: Context,
) : WebView(context),
    HtmlScroller {
    override fun scrollBy(delta: Float): Float {
        val end = (computeVerticalScrollRange() - height).coerceAtLeast(0)
        val step = delta.roundToInt().coerceIn(-scrollY, (end - scrollY).coerceAtLeast(0))
        scrollBy(0, step)
        // A step below one pixel counts as taken, so a slow drag does not end as if at an edge.
        return if (step == delta.roundToInt()) delta else step.toFloat()
    }

    /** Whether the user touched the page since it was ready, and so may have zoomed it. */
    var touched: Boolean = false

    fun fitWidth() {
        val content = computeHorizontalScrollRange()
        if (width > 0 && content > width) zoomBy((width.toFloat() / content).coerceAtLeast(MIN_FIT_ZOOM))
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        touched = true
        return super.dispatchTouchEvent(event)
    }
}

/** The furthest a page zooms out to fit, so a very wide page stays readable and scrolls instead. */
private const val MIN_FIT_ZOOM = 0.3f

private const val THEME_DARK = android.R.style.Theme_Material
private const val THEME_LIGHT = android.R.style.Theme_Material_Light
