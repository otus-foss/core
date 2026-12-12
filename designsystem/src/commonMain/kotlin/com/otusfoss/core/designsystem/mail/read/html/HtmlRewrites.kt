package com.otusfoss.core.designsystem.mail.read.html

import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens

/**
 * [html] with each remote `<img>` swapped for a dashed placeholder of the same size, so the layout
 * holds while images stay blocked. A placeholder links to the [key]'s show images link. Images with
 * a `data:` or `cid:` source are part of the message and stay. Only real start tags count, found
 * in one linear scan, so text, comments, and style sheets stay as they are.
 */
internal fun withImagePlaceholders(
    html: String,
    key: RenderKey,
): String {
    val placeholders =
        scanHtml(html)
            .tags
            .filter { it.name == "img" && !it.closing && isRemote(it) }
            .map { HtmlEdit(it.start, it.end, imagePlaceholder(it, key, ImagePlaceholder.Blocked, link = true)) }
    return html.withEdits(placeholders)
}

/** Whether the image [tag]'s `src` is a web address, which a placeholder stands in for. */
private fun isRemote(tag: HtmlTag): Boolean = isRemoteAddress(tag.attributes["src"].orEmpty())

/** Whether [address] is a web address, with or without its scheme. */
internal fun isRemoteAddress(address: String): Boolean = REMOTE.containsMatchIn(address)

/**
 * What a placeholder stands for: an image [Blocked] until the user shows it, or one shown from the
 * device that is still [Queued] for its download or whose download [Failed]. [label] names it for
 * screen readers, and the [Queued] and [Failed] ones also write it out, since their mark alone
 * would not tell them apart.
 */
internal enum class ImagePlaceholder(
    val className: String,
    val label: String,
    val writesLabel: Boolean,
) {
    Blocked("blocked", "Show images", writesLabel = false),
    Queued("queued", "Image downloading", writesLabel = true),
    Failed("failed", "Image unavailable", writesLabel = true),
}

/**
 * The placeholder of [kind] that stands in for the image [tag]: with [link], the [key]'s show
 * images link, otherwise an image role. Screen readers hear its label with the image's own `alt`.
 * A tiny image's placeholder, no more than [TINY_PX] on a side, writes nothing, since nothing fits.
 */
internal fun imagePlaceholder(
    tag: HtmlTag,
    key: RenderKey,
    kind: ImagePlaceholder,
    link: Boolean,
): String {
    val tiny = isTiny(tag.text)
    val classes = key.className(kind.className) + if (tiny) " " + key.className(TINY) else ""
    val alt = tag.attributes["alt"]?.trim().orEmpty()
    val label = kind.label + if (alt.isEmpty()) "" else ": " + alt.replace("\"", "&quot;")
    val shared = "class=\"$classes\" style=\"${placeholderSize(tag.text)}\" aria-label=\"$label\""
    val text = if (kind.writesLabel && !tiny) kind.label else ""
    return if (link) "<a href=\"${key.showImagesUrl}\" $shared>$text</a>" else "<span role=\"img\" $shared>$text</span>"
}

/** Whether the image [tag] is at most [TINY_PX] pixels wide or high. */
private fun isTiny(tag: String): Boolean =
    listOf("width", "height").any { side ->
        dimension(tag, side)
            ?.takeIf { it.unit == PX }
            ?.number
            ?.toDoubleOrNull()
            ?.let { it <= TINY_PX } == true
    }

/** The class of a placeholder too small for its mark and words. */
internal const val TINY = "tiny"

/** The largest side, in pixels, of an image too small for its placeholder's mark and words. */
private const val TINY_PX = 16

/**
 * [html] with each `<img>` that gives both sides in pixels held to their ratio. The page's
 * `img{height:auto}` lets an image shrink to a narrow screen, but alone it takes the ratio of the
 * file, so a stretched spacer or a resized banner would lose the shape the mail gave it. The mail's
 * own style comes after the ratio, so it still wins.
 */
internal fun withDeclaredRatios(html: String): String {
    val edits =
        scanHtml(html)
            .tags
            .filter { it.name == "img" && !it.closing }
            .mapNotNull { tag ->
                declaredRatio(tag.text)?.let { ratio ->
                    val style = listOfNotNull("aspect-ratio:$ratio", tag.attributes["style"]).joinToString(";")
                    HtmlEdit(tag.start, tag.end, startTag("img", tag.attributes + ("style" to style)))
                }
            }
    return html.withEdits(edits)
}

/** The image [tag]'s width over its height, as CSS writes a ratio, when it gives both in pixels and neither is zero. */
private fun declaredRatio(tag: String): String? {
    val width = dimension(tag, "width")?.takeIf { it.unit == PX && it.number.toDouble() > 0 }
    val height = dimension(tag, "height")?.takeIf { it.unit == PX && it.number.toDouble() > 0 }
    return if (width != null && height != null) "${width.number}/${height.number}" else null
}

/**
 * The placeholder's size from the image's own. With both sides in pixels it keeps their ratio and
 * still shrinks to the page width; a missing side falls back to the full width or the token height.
 */
private fun placeholderSize(tag: String): String {
    val width = dimension(tag, "width")
    val ratio = declaredRatio(tag)
    return if (width != null && ratio != null) {
        "width:${width.css};max-width:100%;aspect-ratio:$ratio;height:auto"
    } else {
        val height = dimension(tag, "height")
        "width:${width?.css ?: "100%"};height:${height?.css ?: ReadTokens.placeholderHeight.css()}"
    }
}

/** A size an image gives, as a number and `px` or `%`. */
private class Dimension(
    val number: String,
    val unit: String,
) {
    val css: String get() = number + unit
}

/** The size [name] the tag gives in an attribute, where a bare number means pixels, or else in its inline style. */
private fun dimension(
    tag: String,
    name: String,
): Dimension? {
    val match =
        Regex("""(?i)\s$name\s*=\s*["']?(\d+(?:\.\d+)?)(%|px)?""").find(tag)
            ?: Regex("""(?i)[\s;"']$name\s*:\s*(\d+(?:\.\d+)?)(px|%)""").find(tag)
    return match?.let { Dimension(it.groupValues[1], it.groupValues[2].lowercase().ifEmpty { PX }) }
}

/** The style of the placeholders: a dashed `text3` border around a crossed-out image mark. */
internal fun placeholderStyle(
    palette: OtusPalette,
    key: RenderKey,
): String {
    val color = palette.text3.css()
    val mark =
        "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 -960 960 960'%3E" +
            "%3Cpath fill='${color.replace("#", "%23")}' d='$HIDE_IMAGE_PATH'/%3E%3C/svg%3E"
    return cssRule(
        ".${key.className(ImagePlaceholder.Blocked.className)}",
        "display:inline-block",
        "box-sizing:border-box",
        "max-width:100%",
        "vertical-align:middle",
        "border:${ReadTokens.placeholderBorder.css()} dashed $color",
        "border-radius:${ReadTokens.placeholderRadius.css()}",
        "background:url(\"$mark\") center/${ReadTokens.placeholderIcon.css()} no-repeat",
    )
}

private val REMOTE = Regex("""(?i)^\s*(?:https?:)?//""")

/** The Material Symbols `hide_image` path, drawn in the placeholder's center. */
private const val HIDE_IMAGE_PATH =
    "M840-760v440q0 20-12.5 30T800-280q-15 0-27.5-10.5T760-321v-439H320q-20 0-30-12.5T280-800q0-15 " +
        "10-27.5t30-12.5h440q33 0 56.5 23.5T840-760ZM200-120q-33 0-56.5-23.5T120-200v-528l-36-36q-11-11-11-28t11-28" +
        "q11-11 28-11t28 11l680 680q11 11 11 28t-11 28q-11 11-28 11t-28-11l-36-36H200Zm367-160H280q-12 0-18-11t2-21" +
        "l80-107q6-8 16-8t16 8l74 99 33-44-283-283v447h447l-80-80Zm-30-257ZM424-424Z"
