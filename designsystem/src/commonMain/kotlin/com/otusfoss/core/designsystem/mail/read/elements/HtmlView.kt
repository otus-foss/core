package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.mail.read.html.HtmlLink
import com.otusfoss.core.designsystem.mail.read.html.HtmlQuote
import com.otusfoss.core.designsystem.mail.read.html.HtmlScan
import com.otusfoss.core.designsystem.mail.read.html.LocalImage
import com.otusfoss.core.designsystem.mail.read.html.LocalImageState
import com.otusfoss.core.designsystem.mail.read.html.LocalImages
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import com.otusfoss.core.designsystem.mail.read.html.newRenderKey
import com.otusfoss.core.designsystem.mail.read.html.scanHtml
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Shows an HTML document, such as a message body, and scrolls it inside its own bounds. Scripts
 * never run, and frames, forms, and plugins stay blocked. A tapped web, mail, or phone link goes
 * to [onOpenLink] instead of opening in the view; other links do nothing. A held web link goes to
 * [onHoldLink], and holding anything else selects text as usual. Both get the text the link shows
 * with its address. Remote images, styles,
 * and fonts load only while [loadRemote] is true, and no DNS prefetch or preconnect hint is
 * followed without it, so a message cannot report that it was read.
 * Colors follow the theme the user picked, not the platform's dark mode.
 *
 * With [localImages], the view shows the document's remote images from the device instead, with
 * every network load still blocked, whatever [loadRemote] says: a cached image loads through an
 * address only this render knows, and one still downloading or whose download failed shows a
 * placeholder that says so. Only a change of their states builds the page again, as a new view;
 * on Android it opens where the last one was scrolled to.
 *
 * With [onShowRemote] and without [loadRemote], each remote image becomes a dashed placeholder of
 * its size, and tapping one runs [onShowRemote]. A [quote] folds under the body with its author
 * and date and unfolds on a tap, without scripts. The top and bottom of [insets] add room above and
 * under the page, so it can scroll clear of parts that float over the view's edges, such as a
 * header, strips, and an action bar. The bottom one can change, such as when a strip opens or closes,
 * without loading the page again.
 *
 * As a [preview], such as in a card over a list, the view only scrolls: it is as tall as its page
 * up to the height it may take, holding it selects no text and opens no link, and a downward drag
 * that starts at its top goes to the scrolling parent, which can close the card.
 */
@Composable
public fun HtmlView(
    html: String,
    loadRemote: Boolean,
    onOpenLink: (HtmlLink) -> Unit,
    modifier: Modifier = Modifier,
    onHoldLink: (HtmlLink) -> Unit = {},
    onShowRemote: (() -> Unit)? = null,
    quote: HtmlQuote? = null,
    insets: PaddingValues = PaddingValues(),
    localImages: LocalImages? = null,
    preview: Boolean = false,
) {
    val renderKey = remember { newRenderKey() }
    val scroll = remember(preview) { if (preview) HtmlScroll() else null }
    val callbacks =
        HtmlViewCallbacks(
            rememberUpdatedState(onOpenLink),
            rememberUpdatedState(onHoldLink),
            rememberUpdatedState(onShowRemote),
            rememberUpdatedState(localImages?.read),
            scroll,
        )
    val pulls = if (scroll == null) modifier else modifier.pullsParentAtTop(scroll)
    // The view keeps its place while the first page is built.
    BoxWithConstraints(pulls, propagateMinConstraints = true) {
        // The room under the page stays out of the document, so what floats there can change without loading it again.
        val spacers = insets.spacers(maxWidth).copy(bottom = documentRoomBelow)
        rememberSandboxedPage(html, loadRemote, onShowRemote != null, quote, spacers, renderKey, localImages?.states)
            ?.let { SandboxedWebView(it, html, renderKey, callbacks, insets, Modifier) }
    }
}

/**
 * The platform's web view of [page], made by render [renderKey] from [html]. A new page gets a new
 * view, so no page or setting of the last one carries over. It hands taps and requests to the latest
 * [callbacks]. The page scrolls until its end clears the bottom of [insets], and a change of that bottom
 * does not load it again.
 */
@Composable
internal expect fun SandboxedWebView(
    page: SandboxedPage,
    html: String,
    renderKey: RenderKey,
    callbacks: HtmlViewCallbacks,
    insets: PaddingValues,
    modifier: Modifier,
)

/** The empty space, in CSS pixels, that a document keeps under itself for this platform's [SandboxedWebView]. */
internal expect val documentRoomBelow: Int

/**
 * [HtmlView]'s latest callbacks, which a web view made for an earlier composition still reaches. A
 * preview's view reports to [scroll], which is null for any other.
 */
internal class HtmlViewCallbacks(
    private val openLink: State<(HtmlLink) -> Unit>,
    private val holdLink: State<(HtmlLink) -> Unit>,
    private val showRemote: State<(() -> Unit)?>,
    private val readImage: State<(suspend (String) -> LocalImage?)?>,
    val scroll: HtmlScroll?,
) {
    fun openLink(link: HtmlLink) = openLink.value(link)

    fun holdLink(link: HtmlLink) = holdLink.value(link)

    fun showRemote() {
        showRemote.value?.invoke()
    }

    suspend fun readImage(address: String): LocalImage? = readImage.value?.invoke(address)
}

/** How many frames [HtmlView]'s arguments hold still before its page is built. */
private const val SETTLE_FRAMES = 2

/**
 * [HtmlView]'s page, built off the main thread since a message can be large, or null until the
 * first one is ready. While a change of an argument rebuilds it, the last page stays. Arguments
 * that change frame after frame, such as the room in [spacers] being measured, give one page, since
 * each page is a new view that loads the document again.
 */
@Composable
internal fun rememberSandboxedPage(
    html: String,
    loadRemote: Boolean,
    placeholders: Boolean,
    quote: HtmlQuote?,
    spacers: HtmlSpacers,
    key: RenderKey,
    localImages: Map<String, LocalImageState>? = null,
): SandboxedPage? {
    val palette = OtusColors.palette
    val page by produceState<SandboxedPage?>(
        null,
        html,
        loadRemote,
        palette,
        placeholders,
        quote,
        spacers,
        key,
        localImages,
    ) {
        // The room around a page arrives over a few frames, as the parts over it are measured. Each
        // new room restarts this, so the page is built once, for the room that stayed.
        repeat(SETTLE_FRAMES) { withFrameNanos {} }
        value =
            withContext(Dispatchers.Default) {
                sandboxedPage(html, loadRemote, palette, key, PageParts(placeholders, quote, spacers, localImages))
            }
    }
    return page
}

/** Whether [html] sets a text or background color, in a color attribute, a style attribute, or a style sheet. */
internal fun hasOwnColors(html: String): Boolean = scanHtml(html).sets(COLOR_ATTRIBUTES, CSS_COLOR)

/** Whether [html] lays itself out, in a table or on a background of its own, as designed mail does. */
internal fun hasOwnLayout(html: String): Boolean {
    val scan = scanHtml(html)
    return scan.tags.any { it.name == "table" && !it.closing } || scan.sets(BACKGROUND_ATTRIBUTES, CSS_BACKGROUND)
}

/**
 * Whether a start tag has one of [attributes], or a style attribute or style sheet has a
 * [declaration]. The scan is linear, since a message's markup comes from its sender.
 */
private fun HtmlScan.sets(
    attributes: Set<String>,
    declaration: Regex,
): Boolean =
    tags.any { tag -> attributes.any(tag.attributes::containsKey) } ||
        tags.any { tag -> tag.attributes["style"]?.let(declaration::containsMatchIn) == true } ||
        styleSheets.any(declaration::containsMatchIn)

private val BACKGROUND_ATTRIBUTES = setOf("bgcolor", "background")
private val CSS_BACKGROUND = Regex("""(?i)(?:^|[\s;{])background(?:-color|-image)?\s*:""")

private val COLOR_ATTRIBUTES = setOf("color", "bgcolor")
private val CSS_COLOR = Regex("""(?i)(?:^|[\s;{])(?:color|background(?:-color)?)\s*:""")

/** Whether [HtmlView] passes [url] on: web, mail, and phone links, never app or file links. */
internal fun isOpenableLink(url: String): Boolean = url.substringBefore(':').lowercase() in OPENABLE_SCHEMES

private val OPENABLE_SCHEMES = setOf("http", "https", "mailto", "tel")
