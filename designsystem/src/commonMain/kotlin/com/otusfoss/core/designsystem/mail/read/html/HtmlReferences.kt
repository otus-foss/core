package com.otusfoss.core.designsystem.mail.read.html

import com.otusfoss.core.text.replaceWithOneMatcher

/**
 * [value] with its character references read as a browser reads them: every numeric one, and the
 * named ones that spell an address, its spacing, or its quotes. Any other name stays as written.
 */
internal fun decodedReferences(value: String): String =
    if ('&' !in value) value else REFERENCE.replaceWithOneMatcher(value) { referenced(it, value) ?: it.value }

/** What the reference [match] found in [value] stands for, or null when it stays as written. */
private fun referenced(
    match: MatchResult,
    value: String,
): String? {
    val (decimal, hex, name) = match.destructured
    return when {
        decimal.isNotEmpty() -> codePointText(decimal, DECIMAL)

        hex.isNotEmpty() -> codePointText(hex, HEX)

        match.value.endsWith(';') -> NAMED[name] ?: UNCLOSED[name]

        // As in an address, where `&lt=5` is a parameter named lt.
        value.getOrNull(match.range.last + 1) == '=' -> null

        else -> UNCLOSED[name]
    }
}

/** The character numbered [digits], or the replacement character for a number that is none. */
private fun codePointText(
    digits: String,
    radix: Int,
): String {
    val code = digits.trimStart('0').take(MAX_DIGITS).toIntOrNull(radix) ?: 0
    return when {
        code == 0 || code in SURROGATES || code > LAST_CODE_POINT -> REPLACEMENT
        code < FIRST_PAIRED -> code.toChar().toString()
        else -> pairedText(code - FIRST_PAIRED)
    }
}

private fun pairedText(offset: Int): String =
    charArrayOf(
        Char(SURROGATES.first + (offset shr PAIR_BITS)),
        Char(LOW_SURROGATE + (offset and ((1 shl PAIR_BITS) - 1))),
    ).concatToString()

private val REFERENCE = Regex("""&(?:#(\d+)|#[xX]([0-9a-fA-F]+)|([a-zA-Z]+));?""")

private const val DECIMAL = 10
private const val HEX = 16

private val SURROGATES = '\uD800'.code..'\uDFFF'.code
private const val LOW_SURROGATE = 0xDC00
private const val FIRST_PAIRED = 0x10000
private const val LAST_CODE_POINT = 0x10FFFF
private const val PAIR_BITS = 10
private const val REPLACEMENT = "\uFFFD"

/** One digit more than the last code point has, in either radix, so a longer number stays out of range. */
private const val MAX_DIGITS = 8

/** The names a browser also reads without their `;`. */
private val UNCLOSED =
    mapOf(
        "amp" to "&",
        "AMP" to "&",
        "lt" to "<",
        "LT" to "<",
        "gt" to ">",
        "GT" to ">",
        "quot" to "\"",
        "QUOT" to "\"",
        "nbsp" to "\u00A0",
        "shy" to "\u00AD",
        "laquo" to "\u00AB",
        "raquo" to "\u00BB",
    )

private val NAMED =
    mapOf(
        "apos" to "'",
        "period" to ".",
        "sol" to "/",
        "bsol" to "\\",
        "colon" to ":",
        "commat" to "@",
        "num" to "#",
        "quest" to "?",
        "equals" to "=",
        "percnt" to "%",
        "lowbar" to "_",
        "Tab" to "\t",
        "NewLine" to "\n",
        "ensp" to "\u2002",
        "emsp" to "\u2003",
        "thinsp" to "\u2009",
        "ZeroWidthSpace" to "\u200B",
        "zwnj" to "\u200C",
        "zwj" to "\u200D",
        "lrm" to "\u200E",
        "rlm" to "\u200F",
        "NoBreak" to "\u2060",
        "lsquo" to "\u2018",
        "rsquo" to "\u2019",
        "ldquo" to "\u201C",
        "rdquo" to "\u201D",
        "lsaquo" to "\u2039",
        "rsaquo" to "\u203A",
    )
