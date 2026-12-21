package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.mail.read.html.HtmlQuote
import com.otusfoss.core.designsystem.mail.read.html.LocalImageState
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import com.otusfoss.core.designsystem.mail.read.html.css
import com.otusfoss.core.designsystem.mail.read.html.cssRule
import com.otusfoss.core.designsystem.mail.read.html.inertAndSealed
import com.otusfoss.core.designsystem.mail.read.html.inertFramesAndForms
import com.otusfoss.core.designsystem.mail.read.html.inertLinks
import com.otusfoss.core.designsystem.mail.read.html.localPlaceholderStyle
import com.otusfoss.core.designsystem.mail.read.html.placeholderStyle
import com.otusfoss.core.designsystem.mail.read.html.policyHead
import com.otusfoss.core.designsystem.mail.read.html.quoteFold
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
 * holds what each of its marked links shows, by index; see [withLinkMarks].
 */
internal data class SandboxedPage(
    val document: String,
    val loadRemote: Boolean,
    val localImages: Boolean = false,
    val imageAddresses: List<String> = emptyList(),
    val linkTexts: List<String> = emptyList(),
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
 * Frames, plugins, and forms in the body and the quote always become inert, as
 * [inertFramesAndForms] describes: a frame would open a document this function never prepares, and
 * a form would send what the user typed to the sender.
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
 * [placeholders], the [quote], the [spacers], and the states of the [localImages] it shows from
 * the device.
 */
internal class PageParts(
    val placeholders: Boolean = false,
    val quote: HtmlQuote? = null,
    val spacers: HtmlSpacers = HtmlSpacers(),
    val localImages: Map<String, LocalImageState>? = null,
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
    val document =
        if (quote == null) {
            inertFramesAndForms(html)
        } else {
            inertAndSealed(html) + quoteFold(quote, palette, key)
        }
    val links = withLinkMarks(document, key)
    val inert = if (remote) links.html else inertLinks(links.html)
    val shown = local?.let { withLocalImages(inert, it, key, parts.placeholders) }
    val blocked = !remote && parts.placeholders
    val body = withDeclaredRatios(shown?.html ?: if (blocked) withImagePlaceholders(inert, key) else inert)
    val styles =
        pageColors(html, quote, palette) +
            (if (blocked) placeholderStyle(palette, key) else "") +
            (if (shown != null) localPlaceholderStyle(palette, key) else "")
    val margin = if (hasOwnLayout(html)) "0" else "0 ${parts.spacers.right}px 0 ${parts.spacers.left}px"
    val page =
        policyHead(remote, localImages = shown != null) +
            "<meta name=\"viewport\" content=\"width=device-width\">" +
            "<style>body{margin:$margin;overflow-wrap:anywhere}img{max-width:100%;height:auto}$styles</style>" +
            // Spacers, not body padding, since a mail's own styles may reset the body's padding.
            spacer(parts.spacers.top) +
            body +
            spacer(parts.spacers.bottom)
    return SandboxedPage(page, remote, shown != null, shown?.addresses.orEmpty(), links.texts)
}

/**
 * The page colors of a document of [html] and its [quote], as [sandboxedHtml] describes: the
 * [palette]'s text and link colors, or the white page of a document with colors of its own.
 */
private fun pageColors(
    html: String,
    quote: HtmlQuote?,
    palette: OtusPalette,
): String =
    if (hasOwnColors(html) || quote?.html?.let(::hasOwnColors) == true) {
        "body{color:#000;background:#fff}" +
            if (palette.isLight) "" else cssRule("html,body", "background:${palette.bgRegular.css()}")
    } else {
        val scheme = if (palette.isLight) "light" else "dark"
        ":root{color-scheme:$scheme}body{color:${palette.text1.css()}}a{color:${palette.accentLight.css()}}"
    }

/**
 * Empty space above and under a page, and beside one without a layout of its own, in CSS pixels,
 * which are dp at a device-width viewport.
 */
internal data class HtmlSpacers(
    val top: Int = 0,
    val bottom: Int = 0,
    val left: Int = 0,
    val right: Int = 0,
)

/** [HtmlView]'s insets as spacers. */
internal fun PaddingValues.spacers(): HtmlSpacers =
    HtmlSpacers(
        calculateTopPadding().value.roundToInt(),
        calculateBottomPadding().value.roundToInt(),
        calculateLeftPadding(LayoutDirection.Ltr).value.roundToInt(),
        calculateRightPadding(LayoutDirection.Ltr).value.roundToInt(),
    )

private fun spacer(height: Int): String = if (height > 0) "<div style=\"height:${height}px\"></div>" else ""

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
