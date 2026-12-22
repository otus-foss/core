package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.mail.inbox.elements.MailboxQuickUse
import com.otusfoss.core.designsystem.shared.controls.elements.CountPill
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import kotlin.math.min

/**
 * The second line of a row that ends in a [quickUse]: the text and [count] at the start, the marks
 * before the quick use. The text shrinks first, down to [InboxTokens.leastLineWidth] at the user's
 * text size. Then marks give way, the user's own last, since the row's description still names them.
 * Where the quick use leaves the text less than that, it takes a line of its own.
 */
@Composable
internal fun QuickUseLine(
    text: CompactRowText,
    quickUse: UiAction,
    count: String?,
    style: LineStyle,
    detail: Color,
) {
    Layout(
        contents =
            listOf(
                { RowLineText(text.second, style, detail) },
                { if (count != null) CountPill(count, color = detail) },
                { RowMarks(text.marks, detail) },
                { MailboxQuickUse(quickUse, Modifier.spoken(text.quickUseDescription)) },
            ),
    ) { parts, constraints ->
        val (lines, counts, marks) = parts
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val gap = InboxTokens.markGap.roundToPx()
        val width = constraints.maxWidth
        val line = lines.single()
        val use = parts.last().single().measure(loose)
        val number = counts.singleOrNull()?.measure(loose)
        val numberWidth = number?.let { it.width + gap } ?: 0
        val least = min(line.maxIntrinsicWidth(Constraints.Infinity), leastLineWidthPx()) + numberWidth

        val beside = least + gap + use.width <= width
        val end = if (beside) width - use.width - gap else width
        val icons = marks.map { it.measure(loose) }
        val step = gap + (icons.firstOrNull()?.width ?: 0)
        val shown = icons.takeLast(((end - least) / step).coerceAtLeast(0))
        val marksStart = end - shown.size * step
        val words = line.measure(loose.copy(maxWidth = (marksStart - numberWidth).coerceAtLeast(0)))

        val first = listOfNotNull(words, number, use.takeIf { beside }) + shown
        val lineHeight = first.maxOf { it.height }
        val useTop = if (beside) centered(use, lineHeight) else lineHeight + InboxTokens.lineGap.roundToPx()
        layout(width, if (beside) lineHeight else useTop + use.height) {
            words.placeRelative(0, centered(words, lineHeight))
            number?.placeRelative(words.width + gap, centered(number, lineHeight))
            shown.forEachIndexed { index, icon ->
                icon.placeRelative(marksStart + gap + index * step, centered(icon, lineHeight))
            }
            use.placeRelative(width - use.width, useTop)
        }
    }
}

private fun Modifier.spoken(description: String?): Modifier =
    if (description == null) this else semantics { contentDescription = description }

/** What a line's text keeps before something beside it makes room, at the user's text size. */
internal fun Density.leastLineWidthPx(): Int = (InboxTokens.leastLineWidth * fontScale.coerceAtLeast(1f)).roundToPx()

/** Where [part] starts to stand in the middle of a line [height] tall. */
internal fun centered(
    part: Placeable,
    height: Int,
): Int = Alignment.CenterVertically.align(part.height, height)
