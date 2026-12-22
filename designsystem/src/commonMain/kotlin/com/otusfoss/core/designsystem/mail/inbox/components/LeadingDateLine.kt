package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import kotlin.math.max
import kotlin.math.min

/**
 * The first line of a row whose date leads: [line], then [date] at the end. A long date at a large
 * text size would leave the line a letter or two, so where it would get less than
 * [InboxTokens.leastLineWidth] at that size, the date takes a line of its own under it.
 */
@Composable
internal fun LeadingDateLine(
    line: @Composable () -> Unit,
    date: @Composable () -> Unit,
) {
    Layout(contents = listOf(line, date)) { (lines, dates), constraints ->
        val gap = InboxTokens.markGap.roundToPx()
        val width = constraints.maxWidth
        val trailing = dates.single().measure(constraints.copy(minWidth = 0, minHeight = 0))
        val least = min(lines.single().maxIntrinsicWidth(Constraints.Infinity), leastLineWidthPx())
        val beside = least + gap + trailing.width <= width
        val room = if (beside) width - gap - trailing.width else width
        val words = lines.single().measure(Constraints(minWidth = room, maxWidth = room))

        val lineHeight = if (beside) max(words.height, trailing.height) else words.height
        val dateTop = if (beside) centered(trailing, lineHeight) else lineHeight + InboxTokens.lineGap.roundToPx()
        layout(width, if (beside) lineHeight else dateTop + trailing.height) {
            words.placeRelative(0, centered(words, lineHeight))
            trailing.placeRelative(width - trailing.width, dateTop)
        }
    }
}
