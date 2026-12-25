package com.otusfoss.core.settings.domain

/** The [lines] of a license that belong together. An [underlined] one has a rule under it, as a heading does. */
internal class LicenseParagraph(
    val lines: List<String>,
    private val underlined: Boolean = false,
) {
    private val start = lines.first().trim()

    val indent: Int = lines.minOf { line -> line.indexOfFirst { !it.isWhitespace() } }

    val isCentered: Boolean get() = indent >= CENTERED_INDENT && !underlined

    val isCopyright: Boolean get() = CopyrightLine.containsMatchIn(start)

    /** Whether this names what follows it. A numbered line right before the [next] number is a point instead. */
    fun isHeading(next: LicenseParagraph?): Boolean =
        when {
            underlined || MarkdownHeading.containsMatchIn(start) -> true
            lines.size > 1 -> false
            NumberedHeading.matches(start) -> next == null || !NumberedPoint.containsMatchIn(next.start)
            else -> isBareTitle()
        }

    private fun isBareTitle() =
        start.length <= TITLE_LENGTH &&
            start.last() !in SENTENCE_ENDS &&
            NotATitle.none { it.containsMatchIn(start) }

    /** Whether this is a point, set apart from the text at [margin] by its marker or by its indent. */
    fun isPoint(margin: Int): Boolean =
        indent - margin >= POINT_INDENT ||
            (PointMarker.containsMatchIn(start) && !NumberedSection.containsMatchIn(start))

    /** The lines as one text. A title keeps its breaks, and so does a line that ended early in a file [width] wide. */
    fun joined(width: Int): String =
        lines
            .zipWithNext { line, next ->
                line.words() +
                    if (isCentered || breaksOnPurpose(line, next, width)) "\n" else " "
            }.plus(lines.last().words())
            .joinToString("")

    /** This paragraph, or its first line apart when that is a heading in capitals right above its text. */
    fun splitHeading(width: Int): List<LicenseParagraph> {
        val inCapitals = lines.size > 1 && start == start.uppercase() && !isCentered && !isCopyright
        if (!inCapitals || !breaksOnPurpose(lines[0], lines[1], width)) return listOf(this)
        return listOf(LicenseParagraph(lines.take(1), underlined = true), LicenseParagraph(lines.drop(1), underlined))
    }
}

/** The paragraphs of [text] in its order, without what only draws lines and boxes. */
internal fun licenseParagraphs(text: String): List<LicenseParagraph> {
    val found = mutableListOf<LicenseParagraph>()
    var open = emptyList<String>()

    fun close(underlined: Boolean = false) {
        if (open.isNotEmpty()) found += LicenseParagraph(open, underlined)
        open = emptyList()
    }

    text.replace(MarkdownLink, "$1").lineSequence().map { it.unboxed().trimEnd() }.forEach { line ->
        when {
            line.isEmpty() -> {
                close()
            }

            Rule.matches(line) -> {
                close(underlined = open.size == 1)
            }

            else -> {
                if (startsAnew(line, after = open.lastOrNull())) close()
                open += line
                if (MarkdownHeading.containsMatchIn(line)) close()
            }
        }
    }
    close()
    val width = found.lineWidth()
    return found.flatMap { it.splitHeading(width) }
}

/** How long a line gets before the file breaks it. */
internal fun List<LicenseParagraph>.lineWidth(): Int =
    flatMap { it.lines }.maxOfOrNull { it.length }?.coerceAtMost(WIDEST_LINE) ?: 0

/** The text of a line in a box drawn with asterisks, or the line itself. */
private fun String.unboxed(): String = BoxedLine.matchEntire(trim())?.let { it.groupValues[1].trim() } ?: this

/** A heading or a point needs no empty line before it. A number that wrapped to a new line is neither. */
private fun startsAnew(
    line: String,
    after: String?,
): Boolean =
    MarkdownHeading.containsMatchIn(line) ||
        (PointMarker.containsMatchIn(line.trim()) && after != null && after.last() in POINT_ENDS)

/** Whether [line] ends early: before or after a copyright line, or where the next word still had room. */
private fun breaksOnPurpose(
    line: String,
    next: String,
    width: Int,
): Boolean {
    val following = next.trim()
    val hasRoom = line.length + 1 + following.substringBefore(' ').length <= width
    return when {
        CopyrightLine.containsMatchIn(following) -> true
        following.first().isLowerCase() -> false
        CopyrightLine.containsMatchIn(line) -> true
        else -> hasRoom && line.length < width * SHORT_LINE && !EndsInPlainWord.containsMatchIn(line)
    }
}

private fun String.words(): String = trim().replace(MarkdownHeading, "").replace(Spaces, " ")

/** From here a line stands in the middle of its file, and from here past the margin it is a point. */
private const val CENTERED_INDENT = 10
private const val POINT_INDENT = 4

private const val TITLE_LENGTH = 60
private const val SENTENCE_ENDS = ".:;,>)"
private const val POINT_ENDS = ".:;,"

/** Some files break no lines at all, which says nothing about where a line ends early. */
private const val WIDEST_LINE = 80

/** A line this much shorter than the widest one ended before its text needed to wrap. */
private const val SHORT_LINE = 2 / 3f

private val Spaces = Regex("""\s+""")
private val Rule = Regex("""\s*[-=*_]{3,}""")
private val BoxedLine = Regex("""\*(\s.*)?\*""")
private val MarkdownLink = Regex("""\[([^\]]+)\]\([^)]+\)""")
private val MarkdownHeading = Regex("""^#{1,6} """)
private val CopyrightLine = Regex("""^(<\w+>\s+|\W*)Copyright\s*([©(]|\d)""")
private val PointMarker = Regex("""^([-*•.]|\d+[.)]|\(?[a-z]\)|\([ivx]+\)|\(\d\)) +\S""")
private val NumberedPoint = Regex("""^\d+\. """)
private val NumberedHeading = Regex("""\d+(\.\d+)*\.? \S.{0,60}""")

/** A numbered paragraph that opens with its own name, as in "2. Grant of Copyright License. Subject to". */
private val NumberedSection = Regex("""^\d+\. [A-Z][A-Za-z ]{2,43}\. +[A-Z]""")
private val EndsInPlainWord = Regex("""(^|\s)[a-z]+$""")
private val NotATitle = listOf(Regex("^(Copyright|-)"), Regex("://"), PointMarker)
