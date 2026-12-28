package com.otusfoss.core.designsystem.mail.read.elements

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.ContextThemeWrapper
import android.view.View
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.offset
import androidx.compose.ui.viewinterop.AndroidView
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import com.otusfoss.core.designsystem.mail.read.html.isShowImagesLink
import com.otusfoss.core.designsystem.mail.read.html.linkOf
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import kotlin.math.roundToInt

/**
 * More than anything floating under a page takes. This web view has no inset of its own, so the
 * document keeps this much room under itself, and the view reaches below its box by what is not needed.
 */
private const val DOCUMENT_ROOM_BELOW = 480

internal actual val documentRoomBelow: Int = DOCUMENT_ROOM_BELOW

internal actual val darkensPages: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

internal actual val marksAddressLinks: Boolean = true

/**
 * How tall [documentRoomBelow] is on screen, in pixels, at [scale] pixels per CSS pixel. On a page
 * [pageWidths] times as wide as the view, the document makes that room as much taller, up to where
 * the page stops zooming out to fit.
 */
internal fun roomOnScreen(
    pageWidths: Float,
    scale: Float,
): Float = documentRoomBelow * pageWidths.coerceIn(1f, 1f / MIN_FIT_ZOOM) * scale

@Composable
internal actual fun SandboxedWebView(
    page: SandboxedPage,
    renderKey: RenderKey,
    callbacks: HtmlViewCallbacks,
    scroll: HtmlScroll,
    insets: PaddingValues,
    modifier: Modifier,
) {
    val palette = OtusColors.palette
    key(page) {
        val session = remember { PageSession(restoreY = scroll.place) }
        // A view whose drawing process ended cannot draw again, so it leaves.
        if (!session.gone) {
            AndroidView(
                factory = { context ->
                    val images = LocalImageResponses(page, renderKey, callbacks::readImage).takeIf { page.localImages }
                    val links = LinkClient(renderKey, page, callbacks, images, session, scroll)
                    sandboxedWebView(context, page, darken = !palette.isLight, links).apply {
                        scroll.follow(this, page.topSpacer * resources.displayMetrics.density)
                        if (session.restoreY == 0) scroll.scrolledTo(0f)
                        setOnScrollChangeListener { _, _, y, _, _ ->
                            // Until the page is back at its place, what it reports would replace that place.
                            if (session.restoreY == 0) scroll.scrolledTo(y.toFloat())
                        }
                        // Holding a preview selects nothing and opens nothing.
                        setOnLongClickListener { callbacks.preview || links.hold(this) }
                        loadDataWithBaseURL(null, page.document, "text/html", "utf-8", null)
                        // A view released before it drew still reports, and must not stand for the next one.
                        onceDrawn { if (!session.released) callbacks.shown() }
                    }
                },
                modifier =
                    modifier.reachingBelow {
                        // The document's room as the page is zoomed, less the room something floats in.
                        val room = roomOnScreen(session.pageWidths, session.scale ?: density)
                        (room - insets.calculateBottomPadding().toPx()).roundToInt()
                    },
                onRelease = { view ->
                    session.released = true
                    view.setOnScrollChangeListener(null)
                    scroll.leave(view)
                    view.destroy()
                },
            )
        }
    }
}

/**
 * Measures the content [reach] pixels taller than its box and cuts off what hangs below, so a web
 * view can scroll the end of its page that much higher without the page changing.
 */
private fun Modifier.reachingBelow(reach: Density.() -> Int): Modifier =
    clipToBounds().layout { measurable, constraints ->
        val extra = reach().coerceAtLeast(0)
        val content = measurable.measure(constraints.offset(vertical = extra))
        layout(content.width, constraints.constrainHeight(content.height - extra)) { content.place(0, 0) }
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

/**
 * One web view's page: the scroll position it opens at, [restoreY], used once; whether it is
 * [ready], laid out and scrolled there; whether its view was [released], after which nothing
 * touches it; and whether its drawing process is [gone]. Its [scale] is in view pixels per CSS
 * pixel, null until it zooms from the screen's density, and its content is [pageWidths] times as
 * wide as the view shows without zoom.
 */
private class PageSession(
    var restoreY: Int,
) {
    var ready: Boolean = false
    var released: Boolean = false
    var gone: Boolean by mutableStateOf(false)
    var scale: Float? by mutableStateOf(null)
    var pageWidths: Float by mutableFloatStateOf(1f)
}

/**
 * Keeps every navigation out of the view; a tapped openable link goes to the [callbacks]' link
 * opener with its text from the [page]'s, a held web link to their hold, and a tapped image
 * placeholder to their show remote. With [images], the page's requests go to them. Once the page
 * lays out, it scrolls as its [session] says. [scroll] hears of each zoom.
 */
private class LinkClient(
    private val key: RenderKey,
    private val page: SandboxedPage,
    private val callbacks: HtmlViewCallbacks,
    private val images: LocalImageResponses?,
    private val session: PageSession,
    private val scroll: HtmlScroll,
) : WebViewClient() {
    /** How far the page is zoomed sets how far its view reaches below its box. */
    override fun onScaleChanged(
        view: WebView,
        oldScale: Float,
        newScale: Float,
    ) {
        if (session.released) return
        session.scale = newScale
        scroll.zoomedTo(newScale / view.resources.displayMetrics.density)
        // WebView fits a wide page itself or as fitWidth asks, and may report it after the page is ready.
        if (!session.ready || (view as? FittingWebView)?.touched != true) scroll.fitted()
    }

    /** Android closes the app unless each view of an ended drawing process says it copes. */
    override fun onRenderProcessGone(
        view: WebView,
        detail: RenderProcessGoneDetail?,
    ): Boolean {
        session.gone = true
        return true
    }

    override fun shouldInterceptRequest(
        view: WebView,
        request: WebResourceRequest,
    ): WebResourceResponse? =
        images?.respond(request.url.toString())
            ?: refusedRemote(request.url.toString(), page.loadRemote, callbacks::refusesRemote)

    override fun shouldOverrideUrlLoading(
        view: WebView,
        request: WebResourceRequest,
    ): Boolean {
        val url = request.url.toString()
        val tapped = request.isForMainFrame && request.hasGesture()
        when {
            tapped && isShowImagesLink(url, key) -> callbacks.showRemote()
            tapped && isOpenableLink(url) -> callbacks.openLink(linkOf(url, page.linkTexts, key))
        }
        return true
    }

    /**
     * Passes on the web link held in [view], and returns whether there is one, so holding anything
     * else still selects text. The view answers a handled hold with the platform's haptic.
     */
    fun hold(view: WebView): Boolean {
        val held = view.hitTestResult
        return when (held.type) {
            WebView.HitTestResult.SRC_ANCHOR_TYPE -> hold(held.extra.orEmpty())
            WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> holdImageLink(view)
            else -> false
        }
    }

    private fun hold(url: String): Boolean {
        val link = linkOf(url, page.linkTexts, key)
        if (link.isWeb) callbacks.holdLink(link)
        return link.isWeb
    }

    /** For an image in a link, the hit test names the image, and the view reports the link's address later. */
    private fun holdImageLink(view: WebView): Boolean {
        val answer =
            Handler(Looper.getMainLooper()) { message ->
                if (!session.released) hold(message.data.getString("url").orEmpty())
                true
            }
        view.requestFocusNodeHref(answer.obtainMessage())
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
        session.pageWidths = view.pageWidths(session.scale)
        view.fitWidth()
        view.touched = false
        // A page the user scrolled while it loaded stays where they put it.
        if (session.restoreY > 0 && view.scrollY == 0) view.scrollTo(0, session.restoreY)
        session.restoreY = 0
        session.ready = true
        scroll.scrolledTo(view.scrollY.toFloat())
    }
}

private const val THEME_DARK = android.R.style.Theme_Material
private const val THEME_LIGHT = android.R.style.Theme_Material_Light
