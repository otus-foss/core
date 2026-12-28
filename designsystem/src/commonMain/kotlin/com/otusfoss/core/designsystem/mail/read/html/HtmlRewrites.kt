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
    val tiny = isTiny(tag)
    val classes = key.className(kind.className) + if (tiny) " " + key.className(TINY) else ""
    val alt = tag.attributes["alt"]?.trim().orEmpty()
    val label = kind.label + if (alt.isEmpty()) "" else ": " + alt.replace("\"", "&quot;")
    val shared = "class=\"$classes\" style=\"${placeholderSize(tag)}\" aria-label=\"$label\""
    val text = if (kind.writesLabel && !tiny) kind.label else ""
    return if (link) "<a href=\"${key.showImagesUrl}\" $shared>$text</a>" else "<span role=\"img\" $shared>$text</span>"
}

/** Whether the image [tag] is at most [TINY_PX] pixels wide or high. */
private fun isTiny(tag: HtmlTag): Boolean =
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
 * The placeholder's size from the image's own. With both sides in pixels it keeps their ratio and
 * still shrinks to the page width; a missing side falls back to the full width or the token height.
 */
private fun placeholderSize(tag: HtmlTag): String {
    val width = dimension(tag, "width")
    val ratio = pixelRatio(tag)
    return if (width != null && ratio != null) {
        "width:${width.css};max-width:100%;aspect-ratio:$ratio;height:auto"
    } else {
        val height = dimension(tag, "height")
        "width:${width?.css ?: "100%"};height:${height?.css ?: ReadTokens.placeholderHeight.css()}"
    }
}

/** The style of the placeholders: a dashed `text3` border around a crossed-out image mark. */
internal fun placeholderStyle(
    palette: OtusPalette,
    key: RenderKey,
): String {
    val color = palette.text3.css()
    val mark =
        "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' " +
            "fill='${color.replace("#", "%23")}' fill-rule='evenodd'%3E" +
            "%3Cpath fill-opacity='.45' d='$HIDDEN_PICTURE_PATH'/%3E%3Cpath d='$HIDDEN_SLASH_PATH'/%3E%3C/svg%3E"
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

/** The two paths of `symbol_hide_image.xml`, drawn in the placeholder's center: the picture, then the slash. */
private const val HIDDEN_PICTURE_PATH =
    "M20.353 15.609C20.749 15.555 21.083 15.264 21.187 14.878C21.244 14.670 21.229 14.449 21.229 " +
        "14.236C21.229 13.903 21.229 13.569 21.229 13.236C21.229 11.801 21.229 10.367 21.229 8.933C21.229 " +
        "8.599 21.229 8.266 21.229 7.932C21.229 7.633 21.231 7.337 21.190 7.040C21.125 6.554 20.975 6.079 " +
        "20.754 5.642C20.591 5.321 20.385 5.015 20.146 4.747C19.462 3.980 18.535 3.462 17.518 3.306C16.880 " +
        "3.209 16.222 3.250 15.579 3.250C14.695 3.250 13.811 3.250 12.927 3.250C12.210 3.250 11.492 3.250 " +
        "10.775 3.250C10.558 3.250 10.342 3.250 10.125 3.250C9.960 3.250 9.794 3.246 9.632 3.284C9.031 3.427 " +
        "8.695 4.103 8.947 4.669C9.055 4.912 9.268 5.091 9.452 5.275C9.747 5.570 10.042 5.865 10.336 " +
        "6.159C12.754 8.577 15.172 10.995 17.589 13.412C18.132 13.955 18.674 14.497 19.217 15.040C19.345 " +
        "15.168 19.469 15.308 19.615 15.416C19.827 15.572 20.092 15.645 20.353 15.609ZM14.270 20.734C14.399 " +
        "20.715 14.524 20.675 14.637 20.609C15.074 20.355 15.259 19.797 15.054 19.333C14.953 19.104 14.759 " +
        "18.936 14.585 18.762C14.314 18.491 14.043 18.220 13.771 17.948C11.342 15.519 8.912 13.090 6.483 " +
        "10.660C6.035 10.212 5.587 9.764 5.139 9.316C4.997 9.174 4.856 9.033 4.714 8.891C4.609 8.786 4.507 " +
        "8.674 4.387 8.585C4.081 8.359 3.665 8.316 3.324 8.491C3.044 8.635 2.848 8.906 2.792 9.215C2.757 " +
        "9.410 2.771 9.614 2.771 9.811C2.771 10.345 2.771 10.879 2.771 11.412C2.771 12.580 2.771 13.747 " +
        "2.771 14.915C2.771 15.282 2.771 15.649 2.771 16.016C2.771 16.331 2.767 16.645 2.809 16.958C2.943 " +
        "17.948 3.418 18.844 4.132 19.537C4.779 20.166 5.637 20.574 6.529 20.700C7.135 20.786 7.758 20.750 " +
        "8.369 20.750C9.303 20.750 10.237 20.750 11.171 20.750C11.838 20.750 12.505 20.750 13.172 " +
        "20.750C13.389 20.750 13.606 20.750 13.823 20.750C13.971 20.750 14.122 20.756 14.270 20.734Z"

private const val HIDDEN_SLASH_PATH =
    "M20.790 21.984C20.934 21.961 21.078 21.914 21.208 21.848C21.873 21.510 22.177 20.690 21.895 " +
        "19.999C21.737 19.614 21.392 19.340 21.105 19.053C20.598 18.546 20.091 18.038 19.583 17.531C15.667 " +
        "13.615 11.752 9.699 7.836 5.783C6.821 4.769 5.807 3.755 4.792 2.740C4.607 2.555 4.428 2.347 4.203 " +
        "2.207C3.786 1.949 3.229 1.930 2.792 2.152C2.143 2.482 1.834 3.273 2.088 3.955C2.151 4.126 2.246 " +
        "4.279 2.367 4.415C2.610 4.687 2.884 4.937 3.143 5.195C3.626 5.678 4.110 6.162 4.594 6.646C6.044 " +
        "8.096 7.495 9.547 8.946 10.998C11.765 13.817 14.584 16.636 17.403 19.455C17.969 20.021 18.535 " +
        "20.587 19.101 21.153C19.298 21.351 19.488 21.574 19.715 21.738C20.022 21.960 20.417 22.042 20.790 " +
        "21.984ZM16.145 9.839C16.406 9.805 16.657 9.715 16.882 9.581C17.589 9.158 17.959 8.312 17.783 " +
        "7.505C17.727 7.248 17.612 7.006 17.462 6.791C17.338 6.614 17.187 6.461 17.010 6.337C16.821 6.205 " +
        "16.612 6.105 16.389 6.048C16.150 5.986 15.901 5.962 15.655 5.993C14.686 6.114 13.916 6.983 13.944 " +
        "7.966C13.953 8.312 14.062 8.650 14.243 8.943C14.357 9.127 14.496 9.290 14.665 9.425C14.858 9.579 " +
        "15.077 9.700 15.314 9.771C15.582 9.851 15.867 9.875 16.145 9.839ZM10.957 17.422C11.087 17.403 " +
        "11.212 17.363 11.325 17.297C11.763 17.042 11.947 16.482 11.741 16.018C11.608 15.720 11.319 15.496 " +
        "11.092 15.270C10.714 14.892 10.336 14.514 9.958 14.136C9.819 13.996 9.684 13.841 9.521 13.728C9.304 " +
        "13.578 9.035 13.519 8.775 13.561C8.563 13.595 8.367 13.693 8.216 13.845C8.054 14.006 7.941 14.217 " +
        "7.809 14.403C7.609 14.685 7.424 14.976 7.233 15.264C7.098 15.468 6.943 15.669 6.869 15.905C6.738 " +
        "16.320 6.851 16.779 7.161 17.083C7.519 17.434 7.986 17.437 8.455 17.437C8.989 17.438 9.524 17.438 " +
        "10.059 17.438C10.354 17.438 10.665 17.465 10.957 17.422Z"
