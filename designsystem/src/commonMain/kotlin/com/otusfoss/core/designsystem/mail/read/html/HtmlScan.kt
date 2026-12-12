package com.otusfoss.core.designsystem.mail.read.html

/**
 * The markup of [html], read once from start to end the way a browser tokenizes it, so the work
 * grows with the document's length whatever it holds. Comments and the text of raw text elements,
 * such as a style sheet, hold no tags.
 */
internal fun scanHtml(html: String): HtmlScan = HtmlScanner(html).scan()

/**
 * What [scanHtml] found: the [tags] in order and the [rawTexts] they enclose. Markup cut off at
 * the end starts at [keep], and [tail] closes a comment or raw text element left open there.
 */
internal class HtmlScan(
    val tags: List<HtmlTag>,
    val rawTexts: List<HtmlRawText>,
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
    private val rawTexts = mutableListOf<HtmlRawText>()
    private var keep = html.length
    private var tail = ""

    fun scan(): HtmlScan {
        var index: Int? = 0
        while (index != null) index = next(index)
        return HtmlScan(tags, rawTexts, keep, tail)
    }

    /** Scans the markup from [from], and returns where to go on, or null at the end. */
    private fun next(from: Int): Int? {
        val start = html.indexOf('<', from)
        val kind = html.getOrNull(start + 1)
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
     * A comment ends at the first `-->` or `--!>`, either of which may share its dashes with the
     * start, as in `<!-->`.
     */
    private fun comment(start: Int): Int? {
        val end =
            COMMENT_ENDS
                .mapNotNull { end -> html.indexOf(end, start + 2).takeIf { it >= 0 }?.let { it + end.length } }
                .minOrNull()
        if (end == null) tail = COMMENT_ENDS.first()
        return end
    }

    /** A doctype or other `<!` and `<?` markup ends at the first `>`. */
    private fun bogusComment(start: Int): Int? {
        val end = html.indexOf('>', start)
        return if (end < 0) cut(start) else end + 1
    }

    /**
     * After `</`, a letter starts an end tag, and `>` makes `</>` that a browser drops. Anything
     * else, such as a space, makes a bogus comment, so `</ a="x>` ends at its first `>`.
     */
    private fun endTagOpen(start: Int): Int? {
        val kind = html.getOrNull(start + 2)
        return when {
            kind == null -> null
            kind == '>' -> start + EMPTY_END_TAG.length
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
        if (end == null) tail = "</$name>"
        return end
    }

    /** Where the first end tag [name] at or after [from] starts, in any case, or null without one. */
    private fun endTagStart(
        name: String,
        from: Int,
    ): Int? {
        var index = html.indexOf("</", from)
        while (index >= 0) {
            val named = html.regionMatches(index + 2, name, 0, name.length, ignoreCase = true)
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

/**
 * Reads a tag from the end of its name, at [index], to past its `>` by the states of an HTML
 * tokenizer, so a tag ends where it ends in a browser. A quote opens a value only right after the
 * `=` that follows a name: in `a=b="c>`, the value is `b="c` and the tag ends at `c>`.
 */
private class TagReader(
    private val html: String,
    var index: Int,
) {
    val attributes = mutableMapOf<String, String>()
    var selfClosing = false
        private set

    /** Reads to past the tag's `>`, and returns false if the markup ends first. */
    fun read(): Boolean {
        var complete: Boolean? = null
        while (complete == null) {
            skip(::isHtmlSpace)
            complete =
                when (html.getOrNull(index)) {
                    null -> false

                    '>' -> true.also { index++ }

                    // A stray `/` is skipped; right before `>`, it marks the tag self-closing.
                    '/' -> null.also { selfClosing = html.getOrNull(++index) == '>' }

                    else -> if (attribute()) null else false
                }
        }
        return complete
    }

    /** Reads one attribute, whose name may start with `=`, and returns false if the markup ends first. */
    private fun attribute(): Boolean {
        val nameStart = index++
        skip { !isHtmlSpace(it) && it !in "/>=" }
        val name = asciiLowercase(html.substring(nameStart, index))
        skip(::isHtmlSpace)
        val value =
            if (html.getOrNull(index) != '=') {
                ""
            } else {
                index++
                value() ?: return false
            }
        if (name !in attributes) attributes[name] = value
        return true
    }

    /** The value after `=`: in quotes, empty before `>`, or else up to whitespace or `>`; null at the markup's end. */
    private fun value(): String? {
        skip(::isHtmlSpace)
        val start = index
        return when (val first = html.getOrNull(index)) {
            null -> {
                null
            }

            '>' -> {
                ""
            }

            '"', '\'' -> {
                val close = html.indexOf(first, start + 1)
                if (close < 0) null else html.substring(start + 1, close).also { index = close + 1 }
            }

            else -> {
                skip { !isHtmlSpace(it) && it != '>' }
                if (index < html.length) html.substring(start, index) else null
            }
        }
    }

    private fun skip(test: (Char) -> Boolean) {
        while (index < html.length && test(html[index])) index++
    }
}

/** Whether [char], after `</` and a raw text element's name, ends that name. */
private fun endsTagName(char: Char?): Boolean = char != null && (isHtmlSpace(char) || char == '/' || char == '>')

/**
 * Whether [char] is whitespace to an HTML parser: tab, line feed, form feed, carriage return, or
 * space. Kotlin's wider whitespace, such as U+000B or U+00A0, is part of a name or value to a
 * browser, and reading it otherwise would split a tag where the browser does not.
 */
private fun isHtmlSpace(char: Char): Boolean = char in HTML_SPACE

private const val HTML_SPACE = " \t\n\u000C\r"

/** Whether [char] is `A` to `Z` or `a` to `z`, the only letters that start a tag in a browser. */
private fun isAsciiLetter(char: Char): Boolean = char in 'a'..'z' || char in 'A'..'Z'

/**
 * [name] with only `A` to `Z` lowercased, as a browser does. Kotlin's wider lowercasing turns the
 * Kelvin sign into `k`, so `<lin\u212A>` would read as a link that the browser does not see.
 */
private fun asciiLowercase(name: String): String =
    CharArray(name.length) {
        name[it].let { char ->
            if (char in
                'A'..'Z'
            ) {
                char + ('a' - 'A')
            } else {
                char
            }
        }
    }.concatToString()

private const val COMMENT_START = "<!--"
private const val EMPTY_END_TAG = "</>"

/** What ends a comment, the usual end first, since it also closes one left open. */
private val COMMENT_ENDS = listOf("-->", "--!>")

/** Elements whose content is text up to their own end tag, so they would swallow what follows. */
private val RAW_TEXT = setOf("style", "script", "textarea", "title", "xmp", "iframe", "noembed", "noframes")
