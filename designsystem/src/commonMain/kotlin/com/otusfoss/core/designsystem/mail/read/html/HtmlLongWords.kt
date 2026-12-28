package com.otusfoss.core.designsystem.mail.read.html

import com.otusfoss.core.text.findAllWithOneMatcher

/**
 * [html] with places to break in the words of its text that are too long to be words, such as a
 * link or a token, so one of them in a table does not make the whole page as wide as itself.
 */
internal fun withBreaksInLongWords(html: String): String =
    html.withEdits(
        scanHtml(html)
            .text
            .flatMap { range -> longWordEdits(html.substring(range), range.first) },
    )

/** The breaks for the long words of [text], which starts at [offset] of the page. */
private fun longWordEdits(
    text: String,
    offset: Int,
): Sequence<HtmlEdit> = LONG_WORD.findAllWithOneMatcher(text).map { it.shiftedBy(offset) }

private fun MatchResult.shiftedBy(offset: Int): HtmlEdit =
    HtmlEdit(offset + range.first, offset + range.last + 1, value.chunked(LONG_WORD_PIECE).joinToString("<wbr>"))

/** Longer than words get, even in German, and only characters of links and codes, so no letter or entity splits. */
private val LONG_WORD = Regex("""[A-Za-z0-9_./:?=%#+~@,!$*()]{31,}""")

private const val LONG_WORD_PIECE = 10
