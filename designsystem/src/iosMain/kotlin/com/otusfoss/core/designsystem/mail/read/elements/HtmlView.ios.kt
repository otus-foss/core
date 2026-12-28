package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.otusfoss.core.designsystem.mail.read.html.HtmlLink
import com.otusfoss.core.designsystem.mail.read.html.LOCAL_IMAGE_SCHEME
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import com.otusfoss.core.designsystem.mail.read.html.isShowImagesLink
import com.otusfoss.core.designsystem.mail.read.html.linkOf
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectZero
import platform.UIKit.UIContextMenuConfiguration
import platform.UIKit.UIEdgeInsetsMake
import platform.UIKit.UIMenu
import platform.WebKit.WKContentRuleList
import platform.WebKit.WKContentRuleListStore
import platform.WebKit.WKContextMenuElementInfo
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationAction
import platform.WebKit.WKNavigationActionPolicy
import platform.WebKit.WKNavigationActionPolicy.WKNavigationActionPolicyAllow
import platform.WebKit.WKNavigationActionPolicy.WKNavigationActionPolicyCancel
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKNavigationTypeLinkActivated
import platform.WebKit.WKUIDelegateProtocol
import platform.WebKit.WKURLSchemeHandlerProtocol
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.WebKit.WKWebsiteDataStore
import platform.darwin.NSObject

/** None: the scroll view's own inset keeps the room under a page. */
internal actual val documentRoomBelow: Int = 0

/** WebKit never recolors a page. */
internal actual val darkensPages: Boolean = false

/**
 * WebKit's own menu on a held mail or phone link would show a mark, and the dialer refuses a number
 * with a `#`. WebKit reports only tapped links anyway.
 */
internal actual val marksAddressLinks: Boolean = false

@Composable
internal actual fun SandboxedWebView(
    page: SandboxedPage,
    renderKey: RenderKey,
    callbacks: HtmlViewCallbacks,
    scroll: HtmlScroll,
    insets: PaddingValues,
    modifier: Modifier,
) {
    var drawn by remember { mutableStateOf<SandboxedPage?>(null) }
    // A preview keeps its drawn page under one that replaces it, such as when an image arrives, until
    // that one has a height, so the card neither blanks nor shrinks in between.
    val kept = drawn?.takeIf { callbacks.preview && it != page }
    Box {
        listOfNotNull(kept, page).forEach { shown ->
            key(shown) { WebPage(shown, renderKey, callbacks, scroll, insets, modifier) { drawn = shown } }
        }
    }
}

/** The web view of one [page]; a preview runs [onDrawn] once it has a height. */
@OptIn(ExperimentalForeignApi::class)
@Composable
private fun WebPage(
    page: SandboxedPage,
    renderKey: RenderKey,
    callbacks: HtmlViewCallbacks,
    scroll: HtmlScroll,
    insets: PaddingValues,
    modifier: Modifier,
    onDrawn: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    // WebKit keeps only a weak reference to its delegates.
    val delegate = remember(renderKey, page) { LinkDelegate(renderKey, page.linkTexts, callbacks) }
    // Points, which are dp.
    val bottom = insets.calculateBottomPadding()
    val follower = remember(scroll) { ScrollFollower(scroll) }
    var loaded by remember { mutableStateOf<WKWebView?>(null) }
    SideEffect { delegate.onLoaded = { loaded = it } }
    LaunchedEffect(loaded) { if (loaded != null) callbacks.shown() }
    val sized =
        if (callbacks.preview) {
            val height = pageHeight(loaded, bottom)
            if (height > 0.dp) SideEffect(onDrawn)
            modifier.height(height)
        } else {
            modifier
        }
    UIKitView(
        factory = {
            // WebKit keeps the handler for as long as the view lives.
            val images = LocalImageHandler(page, renderKey, scope, callbacks::readImage).takeIf { page.localImages }
            htmlWebView(page.document, page.loadRemote, delegate, images, selectsText = !callbacks.preview).apply {
                follower.view = scrollView
                scrollView.delegate = follower
                // A UIKit point is one dp, as the room at the top is measured once the page fits.
                scroll.follow(follower.scroller, page.topSpacer * density)
                scroll.scrolledTo(0f)
            }
        },
        modifier = sized,
        update = { it.scrollView.contentInset = UIEdgeInsetsMake(0.0, 0.0, bottom.value.toDouble(), 0.0) },
        onRelease = { scroll.leave(follower.scroller) },
        // VoiceOver reads the message itself. A preview is one card, which names itself.
        properties = UIKitInteropProperties(isNativeAccessibilityEnabled = !callbacks.preview),
    )
}

/**
 * The height of [view]'s page, which WebKit lays out in the frames after it loaded, and the room
 * [below] it, which its scroll view keeps outside the page; zero until then, so a caller can tell
 * that nothing is drawn yet.
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
private fun pageHeight(
    view: WKWebView?,
    below: Dp,
): Dp {
    val height by produceState(0.dp, view) {
        if (view == null) return@produceState
        repeat(LAYOUT_FRAMES) {
            withFrameNanos {}
            value =
                view.scrollView.contentSize
                    .useContents { height }
                    .dp
        }
    }
    return if (height > 0.dp) height + below else height
}

/** How many frames after a load the page's height is read, about half a second. */
private const val LAYOUT_FRAMES = 30

/** WebKit's own names the iOS version, which the host of a picture has no use for. */
private const val GENERIC_USER_AGENT =
    "Mozilla/5.0 (iPhone; CPU iPhone OS 18_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Mobile/15E148"

@OptIn(ExperimentalForeignApi::class)
private fun htmlWebView(
    document: String,
    loadRemote: Boolean,
    delegate: LinkDelegate,
    images: WKURLSchemeHandlerProtocol?,
    selectsText: Boolean,
): WKWebView {
    val configuration =
        WKWebViewConfiguration().apply {
            defaultWebpagePreferences.allowsContentJavaScript = false
            // Set before the view is made, which keeps its own copy of the configuration.
            preferences.textInteractionEnabled = selectsText
            // Each view gets a fresh store in memory, so cookies and cached responses a
            // message's images leave cannot follow the user to other messages, and images from
            // the device never reach a disk cache of WebKit's own, which is not encrypted.
            websiteDataStore = WKWebsiteDataStore.nonPersistentDataStore()
            // Images shown from the device come through their own scheme, never the network.
            if (images != null) setURLSchemeHandler(images, forURLScheme = LOCAL_IMAGE_SCHEME)
        }
    return WKWebView(CGRectZero.readValue(), configuration).apply {
        navigationDelegate = delegate
        UIDelegate = delegate
        customUserAgent = GENERIC_USER_AGENT
        setOpaque(false)
        if (loadRemote) {
            loadHTMLString(document, baseURL = null)
        } else {
            withNetworkBlock { rules ->
                if (rules != null) configuration.userContentController.addContentRuleList(rules)
                // A page of images from the device never opens without the block beneath it.
                if (rules != null || images == null) loadHTMLString(document, baseURL = null)
            }
        }
    }
}

/**
 * Allows only the document's own load; a tapped openable link goes to the [callbacks]' link
 * opener with its text from [linkTexts], a held web link to their hold, and a tapped image
 * placeholder of this render, by its [key], to their show remote.
 */
private class LinkDelegate(
    private val key: RenderKey,
    private val linkTexts: List<String?>,
    private val callbacks: HtmlViewCallbacks,
) : NSObject(),
    WKNavigationDelegateProtocol,
    WKUIDelegateProtocol {
    /** Runs with the view once its page has loaded. */
    var onLoaded: (WKWebView) -> Unit = {}

    override fun webView(
        webView: WKWebView,
        didFinishNavigation: WKNavigation?,
    ) = onLoaded(webView)

    override fun webView(
        webView: WKWebView,
        decidePolicyForNavigationAction: WKNavigationAction,
        decisionHandler: (WKNavigationActionPolicy) -> Unit,
    ) {
        val url =
            decidePolicyForNavigationAction.request.URL
                ?.absoluteString
                .orEmpty()
        val tapped = decidePolicyForNavigationAction.navigationType == WKNavigationTypeLinkActivated
        when {
            tapped && isShowImagesLink(url, key) -> callbacks.showRemote()
            tapped && isOpenableLink(url) -> callbacks.openLink(tappedLink(url))
        }
        val ownLoad = url == "about:blank"
        decisionHandler(if (ownLoad) WKNavigationActionPolicyAllow else WKNavigationActionPolicyCancel)
    }

    /** WebKit reports a link only when it was tapped, so an unmarked mail or phone address was one. */
    private fun tappedLink(url: String): HtmlLink =
        linkOf(url, linkTexts, key).let { if (it.isWeb) it else it.copy(text = it.text.orEmpty()) }

    /**
     * A held web link shows no menu of WebKit's own, whose preview would open the link. Any other
     * link keeps the menu. Holding a preview does nothing.
     */
    override fun webView(
        webView: WKWebView,
        contextMenuConfigurationForElement: WKContextMenuElementInfo,
        completionHandler: (UIContextMenuConfiguration?) -> Unit,
    ) {
        if (callbacks.preview) return completionHandler(null)
        val url = contextMenuConfigurationForElement.linkURL?.absoluteString
        val link = url?.let { linkOf(it, linkTexts, key) }?.takeIf { it.isWeb }
        if (link != null) callbacks.holdLink(link)
        val menu = { suggested: List<*>? -> UIMenu.menuWithChildren(suggested.orEmpty()) }
        completionHandler(
            if (link != null) null else UIContextMenuConfiguration.configurationWithIdentifier(null, null, menu),
        )
    }
}

/**
 * Passes [use] a content rule list that blocks every web request, compiled once, as Android's
 * `blockNetworkLoads` does beneath the Content Security Policy. Its rules match only web schemes,
 * so the image scheme that `LocalImageHandler` serves from the device stays open. WebKit calls
 * back on the main thread. Null when WebKit cannot compile it; the policy alone still blocks
 * remote content then, and a page that shows images from the device stays empty.
 */
private fun withNetworkBlock(use: (WKContentRuleList?) -> Unit) {
    val cached = networkBlock
    if (cached != null) return use(cached)
    val store = WKContentRuleListStore.defaultStore() ?: return use(null)
    store.compileContentRuleListForIdentifier(
        NETWORK_BLOCK_ID,
        encodedContentRuleList = NETWORK_BLOCK_RULES,
    ) { rules, _ ->
        networkBlock = rules
        use(rules)
    }
}

private var networkBlock: WKContentRuleList? = null

private const val NETWORK_BLOCK_ID = "otus-html-view-network-block"

// Rule filters have no alternation, so each scheme gets its own rule.
private const val NETWORK_BLOCK_RULES =
    """[{"trigger":{"url-filter":"^https?:"},"action":{"type":"block"}},""" +
        """{"trigger":{"url-filter":"^wss?:"},"action":{"type":"block"}}]"""
