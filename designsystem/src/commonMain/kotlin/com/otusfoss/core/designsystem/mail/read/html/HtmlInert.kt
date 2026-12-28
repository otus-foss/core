package com.otusfoss.core.designsystem.mail.read.html

import com.otusfoss.core.text.replaceWithOneMatcher

/**
 * [html] with its frames, plugins, forms, and SVG references made inert. A `<use>` copies a shape
 * into another place, so a few lines of shapes that copy each other keep the drawing process busy
 * for good. A frame or plugin opens a document of its
 * own, and a `srcdoc` frame fills it from markup that reaches this page only as escaped text, so
 * no pass over this page sees its tags. A form sends what the user typed to an address of the
 * sender's choosing.
 *
 * Their start and end tags get an inert name by a plain text replace, as `<link>` does in
 * [inertLinks]. A browser sees one of these tags only where the markup spells its name after a
 * `<`, so the replace cannot miss one, whatever comes before it. [scanHtml] cannot promise that:
 * it follows a browser's tokenizer but not its tree builder, which reads `<style>` inside `<svg>`
 * as markup, for one. The price
 * is that the same letters inside a comment or an attribute value change too, where they do
 * nothing. A renamed frame shows its fallback markup, which passes through every other check as
 * the rest of the message does.
 *
 * Form controls keep their element, so a button drawn for looks still renders, but they are
 * disabled, so they take no text. That part uses the scanner and is for looks only: without a
 * form, a control has nowhere to send anything.
 */
internal fun inertFramesAndForms(html: String): String =
    INERT_TAG
        .replaceWithOneMatcher(html) { "<${it.groupValues[1]}$INERT_PREFIX${it.groupValues[2].lowercase()}" }
        .let { renamed -> renamed.withEdits(scanHtml(renamed).tags.mapNotNull(::disabledEdit)) }

/**
 * [html] made inert, then sealed so markup added after it stays outside. Renaming first matters: a
 * frame read as raw text would seal nothing, and once renamed it is an ordinary element that holds
 * whatever follows.
 */
internal fun inertAndSealed(html: String): String = sealedHtml(inertFramesAndForms(html))

/** The edit that adds `disabled` to a form control's start [tag], or null for any other tag. */
private fun disabledEdit(tag: HtmlTag): HtmlEdit? =
    (tag.start + 1 + tag.name.length)
        .takeIf { tag.name in CONTROLS && !tag.closing }
        ?.let { nameEnd -> HtmlEdit(nameEnd, nameEnd, " disabled") }

private const val INERT_PREFIX = "otus-inert-"

/**
 * A start or end tag of an element that opens a document of its own, sends what the user typed, or
 * copies an SVG shape.
 * The name ends at whitespace, `/`, or `>`, in any case, as in [inertLinks].
 */
private val INERT_TAG =
    Regex("<(/?)(iframe|frame|frameset|object|embed|form|use)(?=[\\s/>])", RegexOption.IGNORE_CASE)

/** Form controls, which stay for their looks. */
private val CONTROLS = setOf("input", "button", "select", "textarea")
