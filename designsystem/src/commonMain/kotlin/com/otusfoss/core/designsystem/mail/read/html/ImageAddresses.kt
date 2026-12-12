package com.otusfoss.core.designsystem.mail.read.html

/**
 * The remote image addresses of the page an `HtmlView` shows for [html] and its [quote], each once,
 * in document order: the addresses its `localImages` states are keyed by. Pass the [quote] only
 * while the view shows it. The markup is read as the view reads it, in one linear scan of real
 * start tags, so an `<img>` inside a comment, a style sheet, or an attribute value does not count,
 * and one inside an inert frame's fallback does.
 *
 * An image's address is its `src`, or, without one, the first candidate of its `srcset`, which
 * ends at whitespace. A repeated attribute keeps its first value, `&amp;`, `&quot;`, and `&#39;`
 * read as a browser reads them, and the ends are trimmed. Only web addresses count: `https:`,
 * `http:`, and ones without a scheme, such as `//host/a.png`; images of the message itself, such
 * as `data:` or `cid:`, do not. Reading a long message takes a while, so call this off the main
 * thread.
 */
public fun shownImageAddresses(
    html: String,
    quote: HtmlQuote? = null,
): List<String> {
    val document = if (quote == null) inertFramesAndForms(html) else inertAndSealed(html) + inertAndSealed(quote.html)
    return scanHtml(document)
        .tags
        .filter { it.name == "img" && !it.closing }
        .mapNotNull(::imageAddress)
        .distinct()
}

/** The image [tag]'s remote address, as [shownImageAddresses] reads it, or null. */
internal fun imageAddress(tag: HtmlTag): String? {
    val src = tag.attributes["src"].orEmpty()
    val candidate = src.ifBlank { firstCandidate(tag.attributes["srcset"].orEmpty()) }
    return decodedReferences(candidate).trim().takeIf(::isRemoteAddress)
}

/**
 * The address of [srcset]'s first candidate, as a browser parses it: leading whitespace and commas
 * skipped, the address running to the next whitespace, and trailing commas dropped.
 */
private fun firstCandidate(srcset: String): String =
    srcset
        .trimStart { it.isWhitespace() || it == ',' }
        .takeWhile { !it.isWhitespace() }
        .trimEnd(',')

/** [value] with the character references a mail's image address commonly holds read as a browser would. */
private fun decodedReferences(value: String): String =
    value
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&#x27;", "'")
        .replace("&amp;", "&")
