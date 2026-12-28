package com.otusfoss.core.designsystem.mail.read.html

/** The stretches of a mail's markup that its reader does not see, in order and apart from each other. */
internal class Unseen(
    val ranges: List<IntRange>,
) {
    /** Whether the character at [index] is part of one. */
    fun covers(index: Int): Boolean {
        val found = ranges.binarySearchBy(index) { it.first }
        return found >= 0 || ranges.getOrNull(-found - 2)?.contains(index) == true
    }
}

/**
 * [html] without what its reader does not see, for a reader of its text such as a quote or a search
 * for a code; see [unseenParts]. The rest of the markup stays as it was written.
 */
public fun shownHtml(html: String): String {
    val scan = scanHtml(html)
    val unseen = unseenParts(html, scan, HtmlStyles(scan.styleSheets))
    return html.withEdits(unseen.ranges.map { HtmlEdit(it.first, it.last + 1, "") })
}

/**
 * What the reader of [html], scanned as [scan] and styled by [styles], does not see. An element goes
 * whole when nothing in it can show: it is not displayed, fully clear, clipped to no height, or far
 * off the page. Text alone goes while it is invisible, sized or indented away, or in the color of its
 * background, since an element inside can set each of those back. White is the background where none
 * is set, and a background picture leaves the color unknown, so its text counts as seen.
 */
internal fun unseenParts(
    html: String,
    scan: HtmlScan,
    styles: HtmlStyles,
): Unseen = UnseenReader(html, styles).read(scan)

/** An open element: what its content takes from it, and where it starts when it is the first to be gone. */
private class Element(
    val name: String,
    val look: Look,
    val gone: Boolean,
    val goneFrom: Int?,
)

private class UnseenReader(
    private val html: String,
    private val styles: HtmlStyles,
) {
    private val open = mutableListOf<Element>()
    private val unseen = mutableListOf<IntRange>()

    /** A page has these two even where its markup leaves them out, so their rules count from the start. */
    private val root =
        listOf("html", "body").fold(Look()) { look, name ->
            val tag = HtmlTag("", 0, 0, name, closing = false, selfClosing = false, emptyMap())
            look.inside(tag, styles.effective(tag))
        }

    fun read(scan: HtmlScan): Unseen {
        var from = 0
        scan.tags.forEach { tag ->
            text(from, tag.start)
            if (tag.closing) end(tag) else start(tag)
            from = tag.end
        }
        text(from, scan.keep)
        while (open.isNotEmpty()) pop(html.length)
        return Unseen(unseen)
    }

    private fun text(
        from: Int,
        until: Int,
    ) {
        val top = open.lastOrNull()
        if (top?.gone == true || (top?.look ?: root).seen) return
        if ((from until until).any { !html[it].isWhitespace() }) unseen += from until until
    }

    private fun start(tag: HtmlTag) {
        ENDED_BY[tag.name]?.let { end(it, tag.start) }
        if (tag.name in PARAGRAPH_ENDS) end(PARAGRAPH, tag.start)
        // A browser also stops nesting at some depth, and each tag then costs a short search.
        if (open.size >= DEEPEST) pop(tag.start)
        val parent = open.lastOrNull()
        val declared = styles.effective(tag)
        val gone = parent?.gone == true || tag.name in NEVER_SHOWN || removes(declared)
        val goneFrom = tag.start.takeIf { gone && parent?.gone != true }
        // A `/>` closes an element only in SVG and MathML.
        val foreign = tag.selfClosing && (tag.name in FOREIGN || open.any { it.name in FOREIGN })
        if (tag.name in VOID || foreign) {
            if (goneFrom != null) unseen += goneFrom until tag.end
            return
        }
        open += Element(tag.name, (parent?.look ?: root).inside(tag, declared), gone, goneFrom)
    }

    /** Ends the nearest of the elements [ended], unless one of those it stays within comes first. */
    private fun end(
        implied: Pair<Set<String>, Set<String>>,
        index: Int,
    ) {
        val (ended, within) = implied
        val at = open.indexOfLast { it.name in ended || it.name in within }
        if (at >= 0 && open[at].name in ended) popTo(at, index)
    }

    private fun end(tag: HtmlTag) {
        // What follows `</body>` still goes into the body.
        if (tag.name == "body" || tag.name == "html") return
        val barriers = if (tag.name in TABLE_PARTS || tag.name == "tr") emptySet() else TABLE_PARTS
        val at = open.indexOfLast { it.name == tag.name || it.name in barriers }
        if (at < 0 || open[at].name != tag.name) return
        popTo(at + 1, tag.start)
        pop(tag.end)
    }

    /** Ends the elements from [size] on where the markup stands at [index]. */
    private fun popTo(
        size: Int,
        index: Int,
    ) {
        while (open.size > size) pop(index)
    }

    private fun pop(index: Int) {
        val from = open.removeAt(open.lastIndex).goneFrom
        if (from != null) unseen += from until index
    }
}

private const val DEEPEST = 256

/** The starts that end an open paragraph. A table does not in a page without a doctype, as mail is. */
private val PARAGRAPH_ENDS = BREAKS - "br" - "table" - "tr" - "td" - "th" + "form" + "dl" + "address" + "aside" + "nav"

private val FOREIGN = setOf("svg", "math")

/** By a start tag's name, the elements that it ends, with those it does not look past. */
private val ENDED_BY =
    mapOf(
        "a" to (setOf("a") to TABLE_PARTS),
        "li" to (setOf("li") to TABLE_PARTS + "ul" + "ol"),
        "dt" to (setOf("dt", "dd") to TABLE_PARTS + "dl"),
        "dd" to (setOf("dt", "dd") to TABLE_PARTS + "dl"),
        "tr" to (setOf("tr") to setOf("table")),
        "td" to (setOf("td", "th") to setOf("table", "tr")),
        "th" to (setOf("td", "th") to setOf("table", "tr")),
    )

private val PARAGRAPH = setOf("p") to TABLE_PARTS
