package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.mail.read.html.HtmlQuote
import com.otusfoss.core.designsystem.mail.read.html.LocalImageState
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import com.otusfoss.core.designsystem.mail.read.html.css
import com.otusfoss.core.designsystem.mail.read.html.cssRule
import com.otusfoss.core.designsystem.mail.read.html.inertAndSealed
import com.otusfoss.core.designsystem.mail.read.html.inertLinks
import com.otusfoss.core.designsystem.mail.read.html.localPlaceholderStyle
import com.otusfoss.core.designsystem.mail.read.html.placeholderStyle
import com.otusfoss.core.designsystem.mail.read.html.policyHead
import com.otusfoss.core.designsystem.mail.read.html.quoteFold
import com.otusfoss.core.designsystem.mail.read.html.withBreaksInLongWords
import com.otusfoss.core.designsystem.mail.read.html.withDeclaredRatios
import com.otusfoss.core.designsystem.mail.read.html.withImagePlaceholders
import com.otusfoss.core.designsystem.mail.read.html.withLinkMarks
import com.otusfoss.core.designsystem.mail.read.html.withLocalImages
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * A [sandboxedHtml] [document] and whether it may load remote content, so its view can match it.
 * With [localImages], it shows remote images from the device, and [imageAddresses] holds the remote
 * address of each image it loads under its render key's image addresses, by index. [linkTexts]
 * holds what each of its marked links shows, by index; see [withLinkMarks]. Its text starts
 * [topSpacer] dp down, also once it zoomed out to fit.
 */
internal data class SandboxedPage(
    val document: String,
    val loadRemote: Boolean,
    val localImages: Boolean = false,
    val imageAddresses: List<String> = emptyList(),
    val linkTexts: List<String?> = emptyList(),
    val topSpacer: Int = 0,
)

/**
 * [html] behind a Content Security Policy that blocks every outside resource except, with
 * [loadRemote], images, styles, and fonts. The policy and base styles come first, so the
 * document's own markup cannot load anything before the policy applies. A policy the document
 * declares itself can only block more.
 *
 * A document without colors of its own takes the text and link colors of [palette], the theme the
 * user picked, on the page behind the view. One that sets its own colors, in its body or its quote,
 * keeps the white page and black text its author designed against, so it stays readable on every
 * platform and theme. Under a dark theme, where the view darkens such a document, its outermost
 * background becomes the theme's page color, so the darkened grey of a newsletter's backdrop never
 * shows above, under, or beside the mail; the mail's own boxes keep their darkened colors.
 *
 * Text breaks anywhere rather than running off the page, but a table keeps its words whole, except
 * very long ones such as a link: a table of many columns then grows past the view, which zooms out
 * to fit it, instead of shrinking its columns to a letter.
 *
 * Below room above the page, the message and its quote stay in a box that paints nothing above its
 * top edge, so what they position, even a fixed box, cannot cover the room, where the app shows its
 * words.
 *
 * Frames, plugins, forms, and SVG `<use>` elements in the body and the quote always become inert, as
 * [inertFramesAndForms] describes: a frame would open a document this function never prepares, a
 * form would send what the user typed to the sender, and `<use>` can keep the drawing process busy.
 *
 * Without [loadRemote], DNS prefetching is off and the document's `<link>` elements become inert:
 * the policy does not cover `dns-prefetch` or `preconnect` hints, which would otherwise reach the
 * sender's server, and every other link it could load is blocked anyway. With [placeholders] it
 * also swaps remote images for placeholders. A [quote] follows the sealed body as a fold. [key]
 * names the parts this function adds, so the message cannot fake or restyle them.
 */
internal fun sandboxedHtml(
    html: String,
    loadRemote: Boolean,
    palette: OtusPalette,
    key: RenderKey,
    placeholders: Boolean = false,
    quote: HtmlQuote? = null,
    spacers: HtmlSpacers = HtmlSpacers(),
): String = sandboxedPage(html, loadRemote, palette, key, PageParts(placeholders, quote, spacers)).document

/**
 * What a page holds besides its [sandboxedHtml] document: whether remote images become
 * [placeholders], the [quote], the [spacers], the states of the [localImages] it shows from the
 * device, whether it lies [onCard], a raised card, instead of on the app's page, and whether the
 * view [darkens] a light page under a dark theme.
 */
internal class PageParts(
    val placeholders: Boolean = false,
    val quote: HtmlQuote? = null,
    val spacers: HtmlSpacers = HtmlSpacers(),
    val localImages: Map<String, LocalImageState>? = null,
    val onCard: Boolean = false,
    val darkens: Boolean = darkensPages,
)

/**
 * The [sandboxedHtml] page of [html] with its [parts]. With local images it never loads remote
 * content, whatever [loadRemote] says, and its images show as [withLocalImages] describes, under
 * a policy that also allows images from the device.
 */
internal fun sandboxedPage(
    html: String,
    loadRemote: Boolean,
    palette: OtusPalette,
    key: RenderKey,
    parts: PageParts,
): SandboxedPage {
    val local = parts.localImages
    val remote = loadRemote && local == null
    val quote = parts.quote
    // Sealed also without a quote, so markup cut off at the end cannot take in the spacer under it.
    val document = inertAndSealed(html) + quote?.let { quoteFold(it, palette, key) }.orEmpty()
    val links = withLinkMarks(document, key, marksAddressLinks)
    val inert = if (remote) links.html else inertLinks(links.html)
    val shown = local?.let { withLocalImages(inert, it, key, parts.placeholders) }
    val blocked = !remote && parts.placeholders
    val images = withDeclaredRatios(shown?.html ?: if (blocked) withImagePlaceholders(inert, key) else inert)
    val body = withBreaksInLongWords(images)
    val behind = if (parts.onCard) palette.bgDark else palette.bgRegular
    val styles =
        pageColors(html, quote, palette, behind.takeIf { parts.darkens && !palette.isLight }) +
            (if (blocked) placeholderStyle(palette, key) else "") +
            (if (shown != null) localPlaceholderStyle(palette, key) else "")
    val sides = if (hasOwnLayout(html)) 0 to 0 else parts.spacers.right to parts.spacers.left
    val margin = "0 ${sides.first}px 0 ${sides.second}px"
    val width = parts.spacers.pageWidth - sides.first - sides.second
    val page =
        policyHead(remote, localImages = shown != null) +
            "<meta name=\"viewport\" content=\"width=device-width\">" +
            "<style>body{margin:$margin;overflow-wrap:anywhere}table{overflow-wrap:break-word}" +
            "img{max-width:100%;height:auto}$WIDE_BODY$styles</style>" +
            // Spacers, not body padding, since a mail's own styles may reset the body's padding.
            spacer(parts.spacers.top, width) +
            (if (parts.spacers.top > 0) boxed(body, key) else body) +
            spacer(parts.spacers.bottom, width)
    return SandboxedPage(
        page,
        remote,
        shown != null,
        shown?.addresses.orEmpty(),
        links.texts,
        topSpacer = parts.spacers.top,
    )
}

/**
 * The page colors of a document of [html] and its [quote], as [sandboxedHtml] describes: the
 * [palette]'s text and link colors, or the white page of a document with colors of its own. Such a
 * page takes the color [behind] the view, which is given only where the view darkens it: elsewhere
 * its black text stays black, so it keeps its white page.
 */
private fun pageColors(
    html: String,
    quote: HtmlQuote?,
    palette: OtusPalette,
    behind: Color?,
): String =
    if (hasOwnColors(html) || quote?.html?.let(::hasOwnColors) == true) {
        "body{color:#000;background:#fff}" +
            behind?.let { cssRule("html,body", "background:${it.css()}") }.orEmpty()
    } else {
        val scheme = if (palette.isLight) "light" else "dark"
        ":root{color-scheme:$scheme}body{color:${palette.text1.css()}}a{color:${palette.accentLight.css()}}"
    }

/**
 * Empty space above and under a page, and beside one without a layout of its own, in CSS pixels,
 * which are dp at a device-width viewport. [pageWidth] is the view's width: a page wider than it
 * zooms out to fit, and the space above and under the page grows to stay as tall on screen.
 */
internal data class HtmlSpacers(
    val top: Int = 0,
    val bottom: Int = 0,
    val left: Int = 0,
    val right: Int = 0,
    val pageWidth: Int = 0,
)

/** [HtmlView]'s insets as spacers of a page in a view [width] wide. */
internal fun PaddingValues.spacers(width: Dp): HtmlSpacers =
    HtmlSpacers(
        calculateTopPadding().value.roundToInt(),
        calculateBottomPadding().value.roundToInt(),
        calculateLeftPadding(LayoutDirection.Ltr).value.roundToInt(),
        calculateRightPadding(LayoutDirection.Ltr).value.roundToInt(),
        width.value.roundToInt(),
    )

/**
 * The [body] in a box that paints nothing above its top edge. It clips there only: a box that
 * contained the message's positioned content would have no height, or nothing to scroll to, for a
 * message laid out that way. The box's name holds the render [key], so the message cannot close it,
 * and its style outranks the message's. The layer outranks the message's styles for the boxes a
 * style sheet can add to the page itself.
 */
private fun boxed(
    body: String,
    key: RenderKey,
): String {
    val name = key.className("mail")
    return "<style>@layer{html::before,html::after,body::before,body::after{content:none!important}}</style>" +
        "<$name style=\"display:block!important;position:static!important;margin:0!important;" +
        "transform:none!important;clip-path:inset(0 -99999px -99999px)!important\">$body</$name>"
}

/** Space [height] tall on a page [width] wide, and as much taller as the page is wider than that. */
private fun spacer(
    height: Int,
    width: Int,
): String {
    if (height <= 0) return ""
    val grows =
        if (width >
            0
        ) {
            ";aspect-ratio:$width/$height;max-height:${(height / MIN_FIT_ZOOM).roundToInt()}px"
        } else {
            ""
        }
    return "<div style=\"min-height:${height}px$grows\"></div>"
}

/** The furthest a page zooms out to fit, so a very wide page stays readable and scrolls instead. */
internal const val MIN_FIT_ZOOM = 0.3f

/** The body grows with content wider than the view, so the spacers in it are as wide as the page. */
private val WIDE_BODY = cssRule("body", "min-width:min-content")

/**
 * The remote address of the image [page] loads from [url], when [url] is one of the image
 * addresses of render [key] that the page uses, or null for any other, such as one the message
 * wrote itself.
 */
internal fun localImageAddress(
    page: SandboxedPage,
    key: RenderKey,
    url: String,
): String? = key.imageIndex(url)?.let(page.imageAddresses::getOrNull)

/** How long a web view waits for one image read from the device before it shows the image as missing. */
internal val LOCAL_IMAGE_READ_TIMEOUT: Duration = 10.seconds
