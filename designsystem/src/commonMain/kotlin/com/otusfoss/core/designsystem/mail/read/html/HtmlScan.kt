package com.otusfoss.core.designsystem.mail.read.html

/**
 * The markup of [html], read once from start to end the way a browser tokenizes it, so the work
 * grows with the document's length whatever it holds. Comments and the text of raw text elements,
 * such as a style sheet, hold no tags.
 */
internal fun scanHtml(html: String): HtmlScan = HtmlScanner(html).scan()

/**
 * What [scanHtml] found: the [tags] in order, the ranges of [text] between them, the [rawTexts]
 * they enclose, and where the [comments] are, along with the other markup that a browser reads as
 * one. Markup cut off at the end starts at [keep], and [tail] closes a comment or raw text element
 * left open there.
 */
internal class HtmlScan(
    val tags: List<HtmlTag>,
    val text: List<IntRange>,
    val rawTexts: List<HtmlRawText>,
    val comments: List<IntRange>,
    val keep: Int,
    val tail: String,
) {
    /** The text of every style sheet, including one left open at the end. */
    val styleSheets: List<String> get() = rawTexts.filter { it.name == "style" }.map { it.text }
}

/**
 * A start or end tag that runs from [start] to [end], past its `>`, with its lowercase [name]. A
 * start tag has [attributes] by lowercase name, and a repeated name keeps its first value, as in a
 * browser. [selfClosing] marks a tag that ends in `/>`, which closes it only in SVG and MathML.
 */
internal class HtmlTag(
    private val html: String,
    val start: Int,
    val end: Int,
    val name: String,
    val closing: Boolean,
    val selfClosing: Boolean,
    val attributes: Map<String, String>,
) {
    val text: String get() = html.substring(start, end)
}

/** [text] in place of the markup from [start] to [end]. */
internal class HtmlEdit(
    val start: Int,
    val end: Int,
    val text: String,
)

/**
 * A start tag named [name] with [attributes], each value as written, in double quotes. A name that
 * would not read back as one name, such as one holding `>` or `=`, is left out, so a mail's markup
 * cannot end the tag early.
 */
internal fun startTag(
    name: String,
    attributes: Map<String, String>,
): String =
    "<$name" +
        attributes
            .filterKeys(::readsBackAsOneName)
            .entries
            .joinToString("") { (key, value) -> " $key=\"${value.replace("\"", "&quot;")}\"" } +
        ">"

/** Whether [name] is one attribute name when written back: not empty, without whitespace or any of `/>="'<`. */
private fun readsBackAsOneName(name: String): Boolean =
    name.isNotEmpty() && name.none { isHtmlSpace(it) || it in "/>=\"'<" }

/** This markup with [edits], which are in order and do not overlap. */
internal fun String.withEdits(edits: List<HtmlEdit>): String {
    if (edits.isEmpty()) return this
    return buildString {
        // A plain loop: the markup between edits is copied piece by piece, and each piece needs the last end.
        var last = 0
        edits.forEach { edit ->
            appendRange(this@withEdits, last, edit.start)
            append(edit.text)
            last = edit.end
        }
        appendRange(this@withEdits, last, this@withEdits.length)
    }
}

/** The text of a raw text element such as `<style>`, from [start] to [end]. */
internal class HtmlRawText(
    private val html: String,
    val name: String,
    val start: Int,
    val end: Int,
) {
    val text: String get() = html.substring(start, end)
}

private class HtmlScanner(
    private val html: String,
) {
    private val tags = mutableListOf<HtmlTag>()
    private val text = mutableListOf<IntRange>()
    private val rawTexts = mutableListOf<HtmlRawText>()
    private val comments = mutableListOf<IntRange>()
    private var keep = html.length
    private var tail = ""

    fun scan(): HtmlScan {
        var index: Int? = 0
        while (index != null) index = next(index)
        return HtmlScan(tags, text, rawTexts, comments, keep, tail)
    }

    /** Scans the markup from [from], and returns where to go on, or null at the end. */
    private fun next(from: Int): Int? {
        val start = html.indexOf('<', from)
        val kind = html.getOrNull(start + 1)
        text += from until if (start < 0) html.length else start
        return when {
            start < 0 -> null

            html.startsWith(COMMENT_START, start) -> comment(start)

            kind == '!' || kind == '?' -> bogusComment(start)

            kind == '/' -> endTagOpen(start)

            kind != null && isAsciiLetter(kind) -> tag(start, closing = false)

            // As in a browser, `<` before anything else, such as a digit or `é`, is text.
            else -> start + 1
        }
    }

    /**
     * A comment ends at `>` or `->` right after its start, as in `<!-->`, or else at the first two
     * or more dashes followed by `>` or `!>`, as a browser ends it. Without an end, the [tail] closes it.
     */
    private fun comment(start: Int): Int? {
        val open = start + COMMENT_START.length
        val end =
            when {
                html.startsWith(">", open) -> open + 1
                html.startsWith("->", open) -> open + 2
                else -> commentEnd(open)
            }
        if (end == null) tail = COMMENT_END
        comments += start until (end ?: html.length)
        return end
    }

    /** Past the end of a comment whose text starts at [from], or null without one; one pass forward. */
    private fun commentEnd(from: Int): Int? {
        // A plain loop: each run of dashes is checked once, and the search goes on past it.
        var dashes = html.indexOf("--", from)
        while (dashes >= 0) {
            var after = dashes
            while (html.getOrNull(after) == '-') after++
            val close = listOf(">", "!>").firstOrNull { html.startsWith(it, after) }
            if (close != null) return after + close.length
            dashes = html.indexOf("--", after)
        }
        return null
    }

    /** A doctype or other `<!` and `<?` markup ends at the first `>`. */
    private fun bogusComment(start: Int): Int? {
        val end = html.indexOf('>', start)
        if (end < 0) return cut(start)
        comments += start..end
        return end + 1
    }

    /**
     * After `</`, a letter starts an end tag, and `>` makes `</>` that a browser drops. Anything
     * else, such as a space, makes a bogus comment, so `</ a="x>` ends at its first `>`.
     */
    private fun endTagOpen(start: Int): Int? {
        val kind = html.getOrNull(start + 2)
        return when {
            // A browser shows a trailing `</` as text, which markup added after it would turn into a tag.
            kind == null -> cut(start)

            kind == '>' -> bogusComment(start)

            isAsciiLetter(kind) -> tag(start, closing = true)

            else -> bogusComment(start)
        }
    }

    private fun tag(
        start: Int,
        closing: Boolean,
    ): Int? {
        val nameStart = start + if (closing) 2 else 1
        var nameEnd = nameStart
        // As in a browser, the name runs to whitespace, `/`, or `>`, so `<img-x>` is no image.
        while (nameEnd < html.length && !endsTagName(html[nameEnd])) nameEnd++
        val reader = TagReader(html, nameEnd)
        if (!reader.read()) return cut(start)
        val name = asciiLowercase(html.substring(nameStart, nameEnd))
        // A browser reads an end tag's attributes the same way, to find its end, and then drops them.
        val attributes = if (closing) emptyMap() else reader.attributes
        tags += HtmlTag(html, start, reader.index, name, closing, reader.selfClosing, attributes)
        return if (!closing && name in RAW_TEXT) rawText(name, reader.index) else reader.index
    }

    /** Raw text such as a style sheet runs to its end tag; without one, the [tail] closes it. */
    private fun rawText(
        name: String,
        from: Int,
    ): Int? {
        val end = endTagStart(name, from)
        rawTexts += HtmlRawText(html, name, from, end ?: html.length)
        // An end tag cut off before its `>` is dropped, so the tail closes the element instead.
        val closes = end != null && TagReader(html, end + 2 + name.length).read()
        if (!closes) tail = "</$name>"
        return end
    }

    /** Where the first end tag [name] at or after [from] starts, in any ASCII case, or null without one. */
    private fun endTagStart(
        name: String,
        from: Int,
    ): Int? {
        var index = html.indexOf("</", from)
        while (index >= 0) {
            val named =
                name.indices.all {
                    html.getOrNull(index + 2 + it)?.let { char -> asciiLowercase(char) } ==
                        name[it]
                }
            if (named && endsTagName(html.getOrNull(index + 2 + name.length))) return index
            index = html.indexOf("</", index + 2)
        }
        return null
    }

    /** Drops the cut-off markup from [start] on, and ends the scan. */
    private fun cut(start: Int): Int? {
        keep = start
        return null
    }
}

/** Whether [char], after `</` and a raw text element's name, ends that name. */
private fun endsTagName(char: Char?): Boolean = char != null && (isHtmlSpace(char) || char == '/' || char == '>')

/**
 * Whether [char] is whitespace to an HTML parser: tab, line feed, form feed, carriage return, or
 * space. Kotlin's wider whitespace, such as U+000B or U+00A0, is part of a name or value to a
 * browser, and reading it otherwise would split a tag where the browser does not.
 */
internal fun isHtmlSpace(char: Char): Boolean = char in HTML_SPACE

private const val HTML_SPACE = " \t\n\u000C\r"

/** Whether [char] is `A` to `Z` or `a` to `z`, the only letters that start a tag in a browser. */
private fun isAsciiLetter(char: Char): Boolean = char in 'a'..'z' || char in 'A'..'Z'

private const val COMMENT_START = "<!--"
private const val COMMENT_END = "-->"

/** Elements whose content is text up to their own end tag, so they would swallow what follows. */
private val RAW_TEXT = setOf("style", "script", "textarea", "title", "xmp", "iframe", "noembed", "noframes")
