package com.otusfoss.core.designsystem.mail.read.html

/**
 * The visible text of each `<a>` in [scan], a scan of [html], with its character references read.
 * Comments, hidden elements, and markup add nothing, and a line break or block reads as a space.
 * The link ends where a browser ends it: at its end tag, at the next `<a>`, or with the table cell
 * it was opened in. The text is null when a hidden part of the link may show after all; see
 * [HiddenPart], and when the link holds neither text nor a picture, since its box can still cover
 * the page. It is one pass, since a message's markup comes from its sender.
 */
internal fun linkTexts(
    html: String,
    scan: HtmlScan,
): Map<HtmlTag, String?> {
    val texts = mutableMapOf<HtmlTag, String?>()
    var open: OpenLink? = null
    var from = 0
    val spans = scan.tags.map { Span(it.start, it.end, it) } + scan.comments.map { Span(it.first, it.last + 1, null) }
    // A plain loop: a tag can end the link that the tags before it opened.
    spans.sortedBy { it.start }.forEach { span ->
        open?.add(html, from, span.start)
        from = span.end
        val tag = span.tag ?: return@forEach
        val link = open
        if (link != null && link.endsAt(tag)) {
            texts[link.tag] = link.text()
            open = null
        } else {
            link?.pass(tag)
        }
        if (tag.name == "a" && !tag.closing) open = OpenLink(tag)
    }
    val last = open ?: return texts
    last.add(html, from, scan.keep)
    texts[last.tag] = last.text()
    return texts
}

private class Span(
    val start: Int,
    val end: Int,
    val tag: HtmlTag?,
)

/** The link opened by [tag] while its text is read. */
private class OpenLink(
    val tag: HtmlTag,
) {
    private val text = StringBuilder()
    private var tables = 0

    /** The hidden element being passed. */
    private var hidden: HiddenPart? = null
    private var unsure = false
    private var pictured = false

    /** The text, or null when some of what it leaves out may show, or the link shows nothing to read. */
    fun text(): String? = text.toString().takeUnless { unsure || (!pictured && it.isBlank()) }

    fun add(
        html: String,
        start: Int,
        end: Int,
    ) {
        if (hidden == null && start < end) text.append(decodedReferences(html.substring(start, end)))
    }

    /** Whether [next] ends the link: any `<a>` tag, or the end of a table part opened before the link. */
    fun endsAt(next: HtmlTag): Boolean =
        next.name == "a" || (next.closing && next.name in TABLE_PARTS && tables == 0 && hidden == null)

    fun pass(next: HtmlTag) {
        val step = if (next.closing) -1 else 1
        if (next.name in TABLE_PARTS) tables = (tables + step).coerceAtLeast(0)
        val part = hidden
        when {
            part != null -> pass(next, part)
            !next.closing && next.name !in VOID && hides(next) -> open(HiddenPart(next))
            !next.closing && next.name in PICTURES && !hides(next) -> pictured = true
            next.name in BREAKS -> text.append(' ')
        }
    }

    private fun open(part: HiddenPart) {
        hidden = part
        unsure = unsure || part.unsure
    }

    private fun pass(
        next: HtmlTag,
        part: HiddenPart,
    ) {
        part.pass(next)
        unsure = unsure || part.unsure
        if (part.ended) hidden = null
    }
}

private val PICTURES = setOf("img", "svg", "video")

internal val TABLE_PARTS = setOf("table", "td", "th", "caption")

/** Elements without an end tag. */
internal val VOID = setOf("area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta", "source", "wbr")

/** Elements that end the line before or after them. */
internal val BREAKS =
    setOf("br", "p", "div", "table", "tr", "td", "th", "li", "ul", "ol", "hr", "blockquote", "center", "pre") +
        setOf("section", "article", "header", "footer", "h1", "h2", "h3", "h4", "h5", "h6")
