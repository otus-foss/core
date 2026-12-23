package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import kotlin.math.max

/**
 * What stands at the end of a line. A [button] sits closer to the edge than anything else, and may take
 * a row of its own. A [leaving] one fades out and takes no more room.
 */
internal class LineEnd(
    val button: Boolean,
    val leaving: Boolean = false,
    val content: @Composable () -> Unit,
)

/**
 * The [symbol], [title], and [detail] of a line, and its [end]. The title gives way where they do not
 * fit, unless [wholeTitle]: then the detail goes under it, and the button takes a row of its own
 * rather than cut it. On a line of less than [ReadTokens.lineBesideWidth], measured at the user's text
 * size, a button takes one before any text is cut.
 *
 * Text that finds a new place moves there, and a detail that goes under the title or comes back
 * fades in. A new height is eased into, with the bottom row staying put over the bottom edge.
 */
@Composable
internal fun LineParts(
    symbol: @Composable () -> Unit,
    title: @Composable () -> Unit,
    detail: @Composable () -> Unit,
    end: LineEnd,
    wholeTitle: Boolean,
    modifier: Modifier = Modifier,
) {
    val motion = rememberLineMotion()
    Layout(listOf(symbol, title, detail, end.content), modifier) { parts, constraints ->
        val (symbols, titles, details) = parts
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val mark = symbols.single().measure(loose)
        val inset = (if (end.button) ReadTokens.lineEnd else ReadTokens.lineStart).roundToPx()
        val tail = parts.last().singleOrNull()?.measure(loose.copy(maxWidth = constraints.maxWidth - inset))
        val words = LineWords(titles.single(), details.singleOrNull(), wholeTitle, ReadTokens.lineGap.roundToPx())
        val start = mark.width + words.gap
        val width = constraints.maxWidth - start
        val beside = tail?.let { it.width + words.gap + inset } ?: ReadTokens.lineStart.roundToPx()
        val narrow = (width - inset).toDp() / fontScale.coerceAtLeast(1f) < ReadTokens.lineBesideWidth
        val stacked = tail != null && end.button && width - beside < if (narrow) words.need else words.least
        val room = if (stacked || end.leaving) ReadTokens.lineStart.roundToPx() else beside
        val row = LineRow(mark, words.measured(this, width - room), start, tail.takeUnless { stacked })
        placeLine(constraints, motion, row, below = tail.takeIf { stacked }, end.leaving, inset)
    }
}

/** The first row of a line, with the [tail] that shares it. */
private class LineRow(
    val mark: Placeable,
    val words: PlacedWords,
    val start: Int,
    val tail: Placeable?,
)

private fun MeasureScope.placeLine(
    constraints: Constraints,
    motion: LineMotion,
    row: LineRow,
    below: Placeable?,
    leaving: Boolean,
    inset: Int,
): MeasureResult {
    val padding = Spacing.s.roundToPx()
    val words = row.words.height + padding * 2
    val top = if (leaving) words else max(words, row.tail?.height ?: 0)
    val full = constraints.constrainHeight(top + (below?.height.takeUnless { leaving } ?: 0))
    val rowHeight = if (below == null || leaving) full else top
    val height = motion.height.toward(full)
    val markRoom = motion.rowHeight.toward(rowHeight)
    motion.settle(row.words)
    // The words stand where they end up under the top edge, so they do not follow a moving bottom edge.
    val wordsTop = Alignment.CenterVertically.align(row.words.height, rowHeight)
    val titleTop = motion.titleTop.toward(wordsTop + row.words.titleTop)
    val detailStart = motion.detailStart.toward(row.words.detailStart)
    val end = constraints.maxWidth - inset
    return layout(constraints.maxWidth, height) {
        row.mark.placeRelative(0, Alignment.CenterVertically.align(row.mark.height, markRoom))
        row.words.title.placeRelative(row.start, titleTop)
        row.words.detail?.placeRelativeWithLayer(row.start + detailStart, wordsTop + row.words.detailTop) {
            alpha = motion.detailAlpha
        }
        row.tail?.let { it.placeRelative(end - it.width, Alignment.CenterVertically.align(it.height, rowHeight)) }
        below?.placeRelative(end - below.width, if (leaving) words - padding else height - below.height)
    }
}

/** The [title] and [detail] of a line before their room is known, [gap] apart. */
private class LineWords(
    private val title: Measurable,
    private val detail: Measurable?,
    private val wholeTitle: Boolean,
    val gap: Int,
) {
    private val titleWidth = title.maxIntrinsicWidth(Constraints.Infinity)
    private val detailWidth = detail?.maxIntrinsicWidth(Constraints.Infinity) ?: 0
    private val besideWidth = titleWidth + if (detail == null) 0 else gap + detailWidth

    /** The least width that shows both in full. */
    val need: Int = if (wholeTitle) max(titleWidth, detailWidth) else besideWidth

    /** The least width that cuts nothing that must stay whole. */
    val least: Int = if (wholeTitle) titleWidth else 0

    fun measured(
        scope: MeasureScope,
        width: Int,
    ): PlacedWords {
        val room = Constraints(maxWidth = width.coerceAtLeast(0))
        if (wholeTitle && besideWidth > width) {
            val first = title.measure(room)
            val second = detail?.measure(room)
            return PlacedWords(first, second, under = true, first.height + (second?.height ?: 0), detailStart = 0)
        }
        val cap = if (wholeTitle) width else with(scope) { ReadTokens.lineDetailMaxWidth.roundToPx() }
        val second = detail?.measure(room.copy(maxWidth = cap.coerceIn(0, room.maxWidth)))
        val taken = second?.let { it.width + gap } ?: 0
        val first = title.measure(room.copy(maxWidth = (width - taken).coerceAtLeast(0)))
        val height = max(first.height, second?.height ?: 0)
        return PlacedWords(first, second, under = false, height, detailStart = width - (second?.width ?: 0))
    }
}

/** A line's words with the detail [under] the title, or [detailStart] in from the title's start. */
internal class PlacedWords(
    val title: Placeable,
    val detail: Placeable?,
    val under: Boolean,
    val height: Int,
    val detailStart: Int,
) {
    val titleTop: Int = if (under) 0 else Alignment.CenterVertically.align(title.height, height)
    val detailTop: Int =
        when {
            detail == null -> 0
            under -> title.height
            else -> Alignment.CenterVertically.align(detail.height, height)
        }
}
