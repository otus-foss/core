package com.otusfoss.core.designsystem.mail.read.html

/**
 * A link tapped or held in an `HtmlView`: the [url] it opens, as the browser engine resolved it,
 * and the visible [text] it shows, empty for an image or an image map's area. A mail or phone
 * address that the user tapped has its text too, except on iOS, where it is empty. A null [text]
 * means that no link of the message was tapped, as when a page goes to an address by itself, or that
 * `HtmlView` cannot tell what the link shows, because its markup hides the link, or hides parts of
 * its text in a way that a browser may not follow, or writes text into it from a style sheet, or
 * gives it neither text nor a picture, as a crafted message can do.
 */
public data class HtmlLink(
    public val url: String,
    public val text: String?,
) {
    /** Whether the link opens a web address, not a mail or phone link. */
    public val isWeb: Boolean get() = url.substringBefore(':').lowercase() in WEB_SCHEMES
}

/** [html] whose links carry a mark in their address, and the visible [texts] of the marked links, by index. */
internal class MarkedLinks(
    val html: String,
    val texts: List<String?>,
)

/**
 * [html] with a mark of render [key] at the end of each link's address, which names the link when
 * it is tapped. The web view reports only an address, which several links can share and which it
 * rewrites, so the address alone does not tell which text was tapped. A mark goes after a `#`,
 * where a browser keeps it as written and changes nothing before it. [linkOf] takes it off again.
 *
 * Links to a place in the page stay as they are, and so do mail and phone links without
 * [marksAddresses]. Their mark tells a tapped one from a page that went to such an address by itself.
 */
internal fun withLinkMarks(
    html: String,
    key: RenderKey,
    marksAddresses: Boolean = true,
): MarkedLinks {
    val scan = scanHtml(html)
    val hasBase = scan.tags.any { it.name == "base" }

    fun leaves(address: String) = isMarkable(address, hasBase, marksAddresses)
    val links = scan.tags.filter { tag -> tag.name in LINKS && addresses(tag).any { leaves(it.value) } }
    if (links.isEmpty()) return MarkedLinks(html, emptyList())
    val texts = linkTexts(html, scan)
    val edits = links.mapIndexed { index, tag -> HtmlEdit(tag.start, tag.end, markedTag(tag, key.linkMark(index))) }
    return MarkedLinks(html.withEdits(edits), links.map { if (it.name == "a") texts[it] else "" })
}

/** The link behind [url], reported by a page of render [key] whose marked links show [texts]. */
internal fun linkOf(
    url: String,
    texts: List<String?>,
    key: RenderKey,
): HtmlLink {
    val (address, index) = key.withoutLinkMark(url) ?: return HtmlLink(url, text = null)
    return HtmlLink(address, texts.getOrNull(index))
}

private fun addresses(tag: HtmlTag) = tag.attributes.filterKeys { it in ADDRESSES }

/** A page without a `<base>` resolves an address that starts with `#` to a place in itself. */
private fun isMarkable(
    address: String,
    hasBase: Boolean,
    marksAddresses: Boolean,
): Boolean {
    val start = decodedReferences(address).trimStart { it <= ' ' }
    return when {
        start.isEmpty() -> false
        start.startsWith('#') -> hasBase
        else -> marksAddresses || start.substringBefore(':').lowercase() !in ADDRESS_SCHEMES
    }
}

private fun markedTag(
    tag: HtmlTag,
    mark: String,
): String {
    val attributes = tag.attributes.mapValues { (name, value) -> if (name in ADDRESSES) marked(value, mark) else value }
    val written = startTag(tag.name, attributes)
    return if (tag.selfClosing) written.dropLast(1) + "/>" else written
}

/** A browser drops the spaces that end an address, so they go before [mark] would keep them in it. */
private fun marked(
    address: String,
    mark: String,
): String {
    // Only the end moves: a copy of the address for every space would grow with its length squared.
    var end = address.length
    while (true) {
        while (end > 0 && address[end - 1] <= ' ') end--
        val tail = address.substring(maxOf(0, end - LONGEST_SPACE), end)
        val space = TRAILING_SPACE.find(tail) ?: return address.substring(0, end) + mark
        end -= space.value.length
    }
}

private val TRAILING_SPACE = Regex("""(?:&#0{0,3}(?:9|10|13|32);?|&#[xX]0{0,3}(?:9|[aAdD]|20);?|&Tab;|&NewLine;)$""")
private const val LONGEST_SPACE = 9

private val LINKS = setOf("a", "area")
private val ADDRESSES = setOf("href", "xlink:href")
private val WEB_SCHEMES = setOf("http", "https")
private val ADDRESS_SCHEMES = setOf("mailto", "tel")
