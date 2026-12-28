package com.otusfoss.core.designsystem.mail.read.html

import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/**
 * The fold for [quote] after the body: a header with the author's initials and name and the
 * date, each left out when blank, the quote cut to a few lines that fade out, and a toggle that
 * unfolds it. The toggle is a `<details>` element, so it works without scripts and reads as an
 * expandable button. It comes first in the markup and shows below the quote; the quote stays
 * readable to a screen reader while folded, since it is only clipped.
 */
internal fun quoteFold(
    quote: HtmlQuote,
    palette: OtusPalette,
    key: RenderKey,
): String {
    val fold = key.className("quote")
    val toggle = key.className("toggle")
    val body = key.className("body")
    val text = key.className("text")
    val more = key.className("more")
    val less = key.className("less")
    val header = quoteHeader(QuoteAuthor(quote.name, quote.initials, quote.date, quote.fullDate), key)
    return "<style>${foldStyle(palette, key)}</style><div class=\"$fold\">" +
        "<details class=\"$toggle\"><summary class=\"${key.className("label")}\">" +
        "<span class=\"$more\">Show quoted text</span>" +
        "<span class=\"$less\">Hide quoted text</span>" +
        "<span class=\"${key.className("chevron")}\" aria-hidden=\"true\">›</span></summary></details>" +
        "<div class=\"$body\">$header" +
        "<div class=\"$text\">${inertAndSealed(quote.html)}${deeperQuotes(quote.deeper, key)}</div></div></div>"
}

private fun foldStyle(
    palette: OtusPalette,
    key: RenderKey,
): String {
    val className = { name: String -> "." + key.className(name) }
    val open = "${className("toggle")}[open]"
    val foldedHeight = ReadTokens.textLineHeight * ReadTokens.QUOTE_FOLDED_LINES
    return listOf(
        cssRule(
            className("quote"),
            "display:flex",
            "flex-direction:column",
            "margin-top:${ReadTokens.partGap.css()}",
            "border-left:${ReadTokens.quoteBorder.css()} solid ${palette.bgLight.css()}",
            "padding-left:${(ReadTokens.quoteInset - ReadTokens.quoteBorder).css()}",
            "font-size:${ReadTokens.quoteTextSize.css()}",
            "line-height:${ReadTokens.textLineHeight.css()}",
            "color:${palette.text2.css()}",
        ),
        cssRule(className("toggle"), "order:2", "display:block"),
        cssRule(className("body"), "order:1"),
        cssRule(
            className("label"),
            "display:flex",
            "align-items:center",
            "gap:${Spacing.inlineGap.css()}",
            "min-height:${Sizes.touchTarget.css()}",
            "font-size:${ReadTokens.quoteLabelSize.css()}",
            "font-weight:500",
            "list-style:none",
            "-webkit-tap-highlight-color:transparent",
            "outline:none",
            "user-select:none",
        ),
        cssRule("${className("label")}::-webkit-details-marker", "display:none"),
        // A ring for keyboard focus on the fold and the date; a tap shows none.
        cssRule(
            "${className("label")}:focus-visible,${className("when-label")}:focus-visible",
            "outline:2px solid currentColor",
            "outline-offset:-2px",
        ),
        headerStyle(palette, className),
        cssRule(
            className("text"),
            "margin-top:${ReadTokens.quoteHeaderGap.css()}",
            "max-height:${foldedHeight.css()}",
            "overflow:hidden",
            "-webkit-mask-image:$QUOTE_FADE",
            "mask-image:$QUOTE_FADE",
        ),
        cssRule(
            "$open~${className("body")} ${className("text")}",
            "max-height:none",
            "-webkit-mask-image:none",
            "mask-image:none",
        ),
        cssRule(className("less"), "display:none"),
        cssRule("$open ${className("more")}", "display:none"),
        cssRule("$open ${className("less")}", "display:inline"),
        cssRule(className("chevron"), "display:inline-block", "transform:rotate(90deg)"),
        cssRule("$open ${className("chevron")}", "transform:rotate(-90deg)"),
    ).joinToString("")
}

/** The quote's header, with the author's initials in a circle. */
private fun headerStyle(
    palette: OtusPalette,
    className: (String) -> String,
): String =
    listOf(
        cssRule(
            className("header"),
            "display:flex",
            "align-items:center",
            "gap:${ReadTokens.quoteHeaderGap.css()}",
            "min-height:${ReadTokens.quoteHeaderHeight.css()}",
            "font-size:${ReadTokens.quoteLabelSize.css()}",
            // One line, as in Compose: a long name or date is cut instead of wrapping.
            "white-space:nowrap",
            "overflow:hidden",
        ),
        cssRule(
            className("name"),
            "color:${palette.text1.css()}",
            "font-weight:500",
            "min-width:0",
            "overflow:hidden",
        ),
        cssRule(
            className("avatar"),
            "display:inline-flex",
            "align-items:center",
            "justify-content:center",
            "width:${ReadTokens.quoteAvatarSize.css()}",
            "height:${ReadTokens.quoteAvatarSize.css()}",
            "border-radius:${(ReadTokens.quoteAvatarSize / 2).css()}",
            "background:${palette.bgLight.css()}",
            "font-size:${ReadTokens.quoteInitialsSize.css()}",
            "font-weight:500",
            "flex-shrink:0",
        ),
        cssRule(className("date"), "flex-shrink:0"),
        dateToggleStyle(className),
        deeperStyle(palette, className),
    ).joinToString("")

/** Who wrote a quote, by [name] and [initials], its short [date], and its [fullDate] with the time. */
internal class QuoteAuthor(
    val name: String,
    val initials: String,
    val date: String,
    val fullDate: String,
)

/** Who wrote a quote and its date; the date alone without a name, and nothing without either. */
internal fun quoteHeader(
    author: QuoteAuthor,
    key: RenderKey,
): String {
    val date = if (author.date.isBlank()) "" else dateHtml(author, key)
    val name = if (author.name.isBlank()) "" else nameHtml(author, key)
    return if (name.isEmpty() && date.isEmpty()) "" else "<div class=\"${key.className("header")}\">$name$date</div>"
}

private fun nameHtml(
    author: QuoteAuthor,
    key: RenderKey,
): String =
    "<span class=\"${key.className("avatar")}\">${escaped(author.initials)}</span>" +
        "<span class=\"${key.className("name")}\">${escaped(author.name)}</span>"

/**
 * The short date, or, when there is more to it, a `<details>` that shows the full date and time
 * after a tap on the chevron beside it, without scripts.
 */
private fun dateHtml(
    author: QuoteAuthor,
    key: RenderKey,
): String {
    val date = "<span class=\"${key.className("date")}\">${escaped(author.date)}</span>"
    if (author.fullDate.isBlank() || author.fullDate == author.date) return date
    return "<details class=\"${key.className("when")}\"><summary class=\"${key.className("when-label")}\">" +
        "<span class=\"${key.className("short")}\">$date</span>" +
        "<span class=\"${key.className("full")}\"><span class=\"${key.className("date")}\">" +
        "${escaped(author.fullDate)}</span></span>" +
        "<span class=\"${key.className("date-toggle")}\" aria-hidden=\"true\">›</span></summary></details>"
}

/** [text] safe to put between HTML tags. */
internal fun escaped(text: String): String =
    text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

private val QUOTE_FADE = "linear-gradient(#000 calc(100% * ${ReadTokens.QUOTE_FADE_START}),transparent)"
