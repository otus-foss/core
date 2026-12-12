package com.otusfoss.core.designsystem.mail.read.html

/**
 * [html] with each `<img>` that gives both sides in pixels held to their ratio. The page's
 * `img{height:auto}` lets an image shrink to a narrow screen, but alone it takes the ratio of the
 * file, so a stretched spacer or a resized banner would lose the shape the mail gave it. An image
 * whose own style sets its height or ratio keeps it, as it would in a browser.
 */
internal fun withDeclaredRatios(html: String): String {
    val edits =
        scanHtml(html)
            .tags
            .filter { it.name == "img" && !it.closing }
            .mapNotNull { tag ->
                val own = styleDeclarations(tag)
                pixelRatio(tag)
                    ?.takeIf { "height" !in own && "aspect-ratio" !in own }
                    ?.let { ratio ->
                        val style = listOfNotNull("aspect-ratio:$ratio", tag.attributes["style"]).joinToString(";")
                        HtmlEdit(tag.start, tag.end, startTag("img", tag.attributes + ("style" to style)))
                    }
            }
    return html.withEdits(edits)
}

/** The image [tag]'s width over its height, as CSS writes a ratio, when it gives both in pixels and neither is zero. */
internal fun pixelRatio(tag: HtmlTag): String? {
    val (width, height) =
        listOf("width", "height").map { side ->
            dimension(tag, side)?.takeIf { it.unit == PX && (it.number.toDoubleOrNull() ?: 0.0) > 0 }
        }
    return if (width != null && height != null) "${width.number}/${height.number}" else null
}

/** A size an image gives, as a number and `px` or `%`. */
internal class Dimension(
    val number: String,
    val unit: String,
) {
    val css: String get() = number + unit
}

/**
 * The size [name] the image [tag] gives, as a browser reads it: its inline style's last
 * declaration of [name] when there is one, otherwise its attribute, where a bare number means pixels.
 */
internal fun dimension(
    tag: HtmlTag,
    name: String,
): Dimension? {
    val declared = styleDeclarations(tag)[name]
    val match =
        if (declared !=
            null
        ) {
            STYLE_SIZE.matchEntire(declared)
        } else {
            tag.attributes[name]?.trim()?.let(ATTRIBUTE_SIZE::matchEntire)
        }
    return match?.let { Dimension(it.groupValues[1], it.groupValues[2].lowercase().ifEmpty { PX }) }
}

/** The declarations of the image [tag]'s own `style` by lowercase property; a later one wins, as in CSS. */
private fun styleDeclarations(tag: HtmlTag): Map<String, String> =
    tag.attributes["style"]
        .orEmpty()
        .split(';')
        .mapNotNull { declaration ->
            declaration.split(':', limit = 2).takeIf { it.size == 2 }?.let { (property, value) ->
                property.trim().lowercase() to withoutImportant(value.trim())
            }
        }.toMap()

private val STYLE_SIZE = Regex("""(\d+(?:\.\d+)?)(px|%)""", RegexOption.IGNORE_CASE)
private val ATTRIBUTE_SIZE = Regex("""(\d+(?:\.\d+)?)(px|%)?""", RegexOption.IGNORE_CASE)

/** A trimmed declaration [value] without its `!important`, in one pass, since a mail sets its length. */
private fun withoutImportant(value: String): String {
    val bang = value.lastIndexOf('!')
    val important = bang >= 0 && value.substring(bang + 1).trim().equals("important", ignoreCase = true)
    return if (important) value.substring(0, bang).trim() else value
}
