package com.otusfoss.core.settings.domain

import com.otusfoss.core.settings.domain.LicenseBlock.Kind

/** One part of a license as a page shows it, with its lines joined. */
public data class LicenseBlock(
    val kind: Kind,
    val text: String,
) {
    public enum class Kind {
        /** What the license opens with in the middle of the page: its name, and who holds the copyright. */
        Title,
        Heading,
        Paragraph,

        /** A numbered or lettered point, or another part the license indents. */
        Point,
    }
}

/**
 * The parts of a license [text], which its file breaks at a fixed width. A line that ends early on
 * purpose, such as a copyright line, keeps its break. Every word stays as it is. Only what marks up
 * plain text goes: rules, boxes, the `#` of a heading, and the address behind a Markdown link.
 */
public fun licenseBlocks(text: String): List<LicenseBlock> {
    val paragraphs = licenseParagraphs(text)
    val margin = paragraphs.filterNot { it.isCentered }.minOfOrNull { it.indent } ?: 0
    val width = paragraphs.lineWidth()
    val titles = if (paragraphs.firstOrNull()?.isCentered == true) paragraphs.openingLines() else 0
    return paragraphs.mapIndexed { at, paragraph ->
        val kind = if (at < titles) Kind.Title else paragraph.kind(margin, next = paragraphs.getOrNull(at + 1))
        LicenseBlock(kind, paragraph.joined(width))
    }
}

/** How many paragraphs a centered title takes: itself, and the copyright notice right after it. */
private fun List<LicenseParagraph>.openingLines(): Int = if (getOrNull(1)?.isCopyright == true) 2 else 1

private fun LicenseParagraph.kind(
    margin: Int,
    next: LicenseParagraph?,
): Kind =
    when {
        isCentered || isHeading(next) -> Kind.Heading
        isPoint(margin) -> Kind.Point
        else -> Kind.Paragraph
    }
