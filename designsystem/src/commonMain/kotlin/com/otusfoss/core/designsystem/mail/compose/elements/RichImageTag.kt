package com.otusfoss.core.designsystem.mail.compose.elements

import com.otusfoss.core.designsystem.mail.read.html.HtmlScan
import com.otusfoss.core.designsystem.mail.read.html.scanHtml
import com.otusfoss.core.designsystem.mail.read.html.startTag

/**
 * An `<img>` start tag in a [RichText]'s HTML, from [start] to [end], past its `>`, with its
 * [source], its [width] in pixels when it gives a whole number, and its alt text as [description].
 */
internal class RichImageTag(
    val start: Int,
    val end: Int,
    val source: String,
    val width: Int?,
    val description: String,
)

/**
 * Every `<img>` with a `src` in [html], in order. One linear scan finds them, so a draft that
 * quotes a sender's markup, such as many `<img` without a `>`, cannot stall the editor.
 */
internal fun imageTags(html: String): List<RichImageTag> =
    scanHtml(html)
        .tags
        .filter { it.name == "img" && !it.closing && "src" in it.attributes }
        .map { tag ->
            RichImageTag(
                start = tag.start,
                end = tag.end,
                source = tag.attributes.getValue("src"),
                width = tag.attributes["width"]?.toIntOrNull(),
                description = tag.attributes["alt"].orEmpty().unescaped(),
            )
        }

/** The lists and formats that the text on both sides of an image keeps when it cuts through them. */
private val CARRIED = setOf("ul", "ol", "li", "a", "b", "strong", "i", "em", "u", "s", "strike", "del", "span", "code")

private val LISTS = setOf("ul", "ol")

/** A [CARRIED] element that is open somewhere in a document, and how many [items] a list has had. */
private class OpenTag(
    val name: String,
    val attributes: Map<String, String>,
    val end: Int,
) {
    var items = 0

    /** The start tag again; a numbered list goes on counting at the next number. */
    val again: String
        get() {
            if (name != "ol" || items == 0) return startTag(name, attributes)
            val next = (attributes["start"]?.toIntOrNull() ?: 1) + items
            return startTag(name, attributes + ("start" to "$next"))
        }
}

/**
 * The [html] before, between, and after its [images]. Each piece opens what was open where it
 * starts and closes what is open where it ends, so it reads as it did in one document.
 */
internal fun textAround(
    html: String,
    images: List<RichImageTag>,
): List<String> {
    val scan = scanHtml(html)
    return (listOf(0) + images.map { it.end })
        .zip(images.map { it.start } + html.length)
        .map { (start, end) -> piece(html, scan, start, end) }
}

private fun piece(
    html: String,
    scan: HtmlScan,
    start: Int,
    end: Int,
): String {
    val opened = openAt(html, scan, start)
    val closed = openAt(html, scan, end)
    val inside = scan.tags.filter { it.start >= start && it.end <= end }
    var from = start
    var to = end
    // An element that closes where the piece starts, or opens where it ends, would be left empty.
    for (tag in inside) {
        if (!tag.closing || tag.name != opened.lastOrNull()?.name || html.substring(from, tag.start).isNotBlank()) break
        opened.removeLast()
        from = tag.end
    }
    for (tag in inside.asReversed()) {
        if (tag.closing || tag.name != closed.lastOrNull()?.name || html.substring(tag.end, to).isNotBlank()) break
        closed.removeLast()
        to = tag.start
    }
    return opened.joinToString("") { it.again } +
        html.substring(from, to) +
        closed.asReversed().joinToString("") { "</${it.name}>" }
}

private fun HtmlScan.hasText(
    html: String,
    start: Int,
    end: Int,
): Boolean = text.any { it.first >= start && it.last < end && html.substring(it).isNotBlank() }

/** The elements open at [position], outermost first. */
private fun openAt(
    html: String,
    scan: HtmlScan,
    position: Int,
): MutableList<OpenTag> {
    val open = mutableListOf<OpenTag>()
    scan.tags
        .filter { it.end <= position && it.name in CARRIED }
        .forEach { tag ->
            val same = open.indexOfLast { it.name == tag.name }
            val list = open.indexOfLast { it.name in LISTS }
            when {
                tag.closing -> {
                    if (same >= 0) open.subList(same, open.size).clear()
                }

                tag.name == "li" -> {
                    // A new item ends the one before it, which may have no end tag.
                    if (same > list) open.subList(same, open.size).clear()
                    open.getOrNull(list)?.let { it.items++ }
                    open += OpenTag(tag.name, tag.attributes, tag.end)
                }

                else -> {
                    open += OpenTag(tag.name, tag.attributes, tag.end)
                }
            }
        }
    // An item with no text before the cut shows only after it, so it is not counted yet.
    val item = open.indexOfLast { it.name == "li" }
    if (item > 0 && !scan.hasText(html, open[item].end, position)) open[item - 1].items--
    return open
}

/** Undoes the escapes [imageHtml] writes into an alt text. */
private fun String.unescaped(): String = replace("&lt;", "<").replace("&quot;", "\"").replace("&amp;", "&")
