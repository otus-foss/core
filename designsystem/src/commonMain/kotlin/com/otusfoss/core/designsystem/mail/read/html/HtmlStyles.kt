package com.otusfoss.core.designsystem.mail.read.html

import com.otusfoss.core.text.replaceWithOneMatcher

/**
 * What the styles of a mail say of each element: its `style`, `hidden`, and color attributes, and the
 * rules of its [sheets] that name one tag, class, or id outside an at-rule such as `@media`. A sheet
 * is read once and each selector keeps one value per property, so a huge one costs its length.
 */
internal class HtmlStyles(
    sheets: List<String>,
) {
    private val rules = mutableMapOf<String, MutableMap<String, Declaration>>()

    /** The selectors whose `::before` or `::after` writes text into what they match. */
    private val writing = mutableSetOf<String>()
    private var order = 0

    init {
        sheets.forEach { sheet -> readCssRules(sheet, ::add) }
    }

    /** The declaration that counts for each property of [tag]. */
    fun effective(tag: HtmlTag): Map<String, Declaration> =
        (attributeStyle(tag) + selectors(tag).flatMap { rules[it]?.values.orEmpty() } + inlineStyle(tag))
            .sortedBy { it.weight }
            .associateBy { it.name }

    /** Every declaration of [tag]'s inline style, and the other properties that a rule gives it. */
    fun declared(tag: HtmlTag): List<Declaration> {
        val inline = inlineStyle(tag)
        val named = inline.map { it.name }.toSet()
        return effective(tag).values.filterNot { it.name in named } + inline
    }

    fun writesInto(tag: HtmlTag): Boolean = writing.isNotEmpty() && selectors(tag).any(writing::contains)

    private fun add(
        selectors: String,
        body: String,
    ) {
        // The body is read once, however many selectors share it.
        val declared = body.lowercase().split(';').map { Declaration(it, order++) }
        val read =
            declared
                .filter { it.name in READ }
                .sortedBy { it.weight }
                .associateBy { it.name }
                .values
        val writes = declared.any { it.writes }
        selectors.split(',').map { cssText(it).trim().lowercase() }.forEach { selector ->
            if (writes) generatedInto(selector)?.let(writing::add)
            if (SIMPLE.matches(selector)) keep(selector, read)
        }
    }

    private fun keep(
        selector: String,
        declared: Collection<Declaration>,
    ) {
        val kept = rules.getOrPut(selector) { mutableMapOf() }
        declared
            .map { it.ranked(specificity(selector)) }
            .filter { it.weight >= (kept[it.name]?.weight ?: 0) }
            .forEach { kept[it.name] = it }
    }
}

/** One declaration of a style, in lower case; of two for a property the one of more [weight] counts. */
internal class Declaration(
    private val written: String,
    private val order: Int,
    specificity: Int = 0,
) {
    val name = cssText(written.substringBefore(':')).trim()
    val value = cssText(written.substringAfter(':', "").substringBefore('!')).trim().take(LONGEST_VALUE)
    val weight = (specificity + if ("!important" in written) IMPORTANT else 0).toLong().shl(Int.SIZE_BITS) + order
    val hides = HIDING[name]?.matches(value) == true

    /** Whether it holds an escape or a comment, or part of a string or function that a `;` split. */
    val odd =
        written.any { it in "\\{[" } || "/*" in written || written.count { it == '(' } != written.count { it == ')' } ||
            "'\"".any { quote -> written.count { it == quote } % 2 == 1 }

    /** Whether it is a `content` of more than one sign, which an icon or a mark is not. */
    val writes: Boolean get() = name == "content" && value !in NO_CONTENT && value.trim('"', '\'', ' ').length > 1

    fun ranked(specificity: Int) = Declaration(written, order, specificity)
}

private fun inlineStyle(tag: HtmlTag): List<Declaration> =
    tag.attributes["style"]
        ?.let { style -> decodedReferences(style).lowercase().split(';') }
        .orEmpty()
        .mapIndexed { index, written -> Declaration(written, index, INLINE_STYLE) }

/** What the attributes that style an element say, which any rule overrides. */
private fun attributeStyle(tag: HtmlTag): List<Declaration> {
    if (tag.attributes.isEmpty()) return emptyList()
    return listOfNotNull(
        "display:none".takeIf { "hidden" in tag.attributes },
        tag.attributes["bgcolor"]?.let { "background-color:$it" },
        "background-image:url()".takeIf { "background" in tag.attributes },
        tag.attributes["color"]?.takeIf { tag.name == "font" }?.let { "color:$it" },
        tag.attributes["text"]?.takeIf { tag.name == "body" }?.let { "color:$it" },
        "font-size:medium".takeIf { tag.name == "font" && "size" in tag.attributes },
    ).map { Declaration(decodedReferences(it).lowercase(), order = 0) }
}

private fun selectors(tag: HtmlTag): List<String> =
    listOf(tag.name) +
        tag.attributes["class"]
            ?.let { decodedReferences(it).lowercase().split(' ', '\t', '\n', '\r', '\u000C') }
            .orEmpty()
            .filter(String::isNotEmpty)
            .distinct()
            .map { ".$it" } +
        listOfNotNull(tag.attributes["id"]?.let { "#" + decodedReferences(it).lowercase() })

/** The last tag, class, or id of a [selector] that ends in `::before` or `::after`, or null without one. */
private fun generatedInto(selector: String): String? {
    val target = selector.removeSuffix(":before").removeSuffix(":after")
    if (target == selector) return null
    val rest = target.removeSuffix(":")
    val name = rest.takeLastWhile { it.isLetterOrDigit() || it in "_-" }
    val sign = rest.dropLast(name.length).takeLast(1).takeIf { it == "." || it == "#" }
    return (sign.orEmpty() + name).takeIf { name.isNotEmpty() }
}

private fun specificity(selector: String): Int =
    when (selector.firstOrNull()) {
        '#' -> ID_RULE
        '.' -> CLASS_RULE
        else -> TAG_RULE
    }

/**
 * Calls [rule] with the selectors and the body of each rule of [sheet] that stands on its own, as
 * one pass over the sheet. An at-rule and what its block holds are passed over. A block left open
 * ends with the sheet, as in a browser.
 */
private fun readCssRules(
    sheet: String,
    rule: (selectors: String, body: String) -> Unit,
) {
    val css = withoutCssComments(sheet)
    var from = 0
    var body = 0
    var depth = 0
    var index = 0
    // A plain loop: a string or an escape moves past braces that open nothing.
    while (index < css.length) {
        when (css[index]) {
            '"', '\'' -> index = cssStringEnd(css, index)
            '\\' -> index++
            '{' -> if (depth++ == 0) body = index + 1
            '}' -> if (depth > 0 && --depth == 0) emit(css.substring(from, body - 1), css.substring(body, index), rule)
            ';' -> if (depth == 0) from = index + 1
        }
        if (css.getOrNull(index) == '}' && depth == 0) from = index + 1
        index++
    }
    if (depth > 0) emit(css.substring(from, body - 1), css.substring(body), rule)
}

private fun emit(
    prelude: String,
    body: String,
    rule: (selectors: String, body: String) -> Unit,
) {
    val selectors =
        prelude
            .trim()
            .removePrefix("<!--")
            .removePrefix("-->")
            .trim()
    if (!selectors.startsWith('@')) rule(selectors, body)
}

/** Where the string that opens at [start] ends: at its quote, or at the line's end. */
private fun cssStringEnd(
    css: String,
    start: Int,
): Int {
    var index = start + 1
    while (index < css.length && css[index] != css[start] && css[index] != '\n') {
        index += if (css[index] == '\\') 2 else 1
    }
    return index
}

private fun withoutCssComments(css: String): String =
    buildString {
        var from = 0
        while (from < css.length) {
            val open = css.indexOf("/*", from).takeIf { it >= 0 } ?: css.length
            appendRange(css, from, open)
            val close = css.indexOf("*/", open + 2)
            from = if (close < 0) css.length else close + 2
        }
    }

/** [css] with its escapes read, so `n\6f ne` is `none`. */
private fun cssText(css: String): String =
    if ('\\' !in css) {
        css
    } else {
        CSS_ESCAPE.replaceWithOneMatcher(css) { match ->
            val (hex, other) = match.destructured
            val code = hex.takeIf { it.isNotEmpty() }?.toInt(radix = 16)
            if (code == null) {
                other
            } else {
                code
                    .takeIf { it in 1..Char.MAX_VALUE.code }
                    ?.toChar()
                    ?.toString()
                    .orEmpty()
            }
        }
    }

private val CSS_ESCAPE = Regex("""\\(?:([0-9a-fA-F]{1,6})[ \t\n]?|(.))""")

private const val TAG_RULE = 1
private const val CLASS_RULE = 2
private const val ID_RULE = 3
private const val INLINE_STYLE = 4
private const val IMPORTANT = 5
private const val LONGEST_VALUE = 200

private val SIMPLE = Regex("""(?:[.#]-?)?[_a-z][_a-z0-9-]*""")

private val NO_CONTENT = setOf("", "none", "normal")

private val ZERO = Regex("""(?:0*\.0+|0+)(?:px|pt|em|rem|%)?""")

/** The properties that can hide part of a link, with the values that do. */
private val HIDING =
    mapOf("display" to Regex("none"), "visibility" to Regex("hidden"), "opacity" to ZERO, "font-size" to ZERO)

/** The properties that a rule of a style sheet is read for. */
private val READ =
    HIDING.keys +
        setOf("font", "height", "max-height", "overflow", "overflow-y", "position", "left", "top", "margin-left") +
        setOf("text-indent", "color", "background", "background-color", "background-image", "all")
