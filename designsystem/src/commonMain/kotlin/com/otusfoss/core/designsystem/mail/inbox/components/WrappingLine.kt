package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import kotlin.math.max
import kotlin.math.min

/**
 * A row's [line] with something long at its [end], such as a leading date or a code to copy. At a
 * large text size that would leave the line a letter or two, so where it would get less than
 * [InboxTokens.leastLineWidth] at that size, the end takes a line of its own under it.
 */
@Composable
internal fun WrappingLine(
    line: @Composable () -> Unit,
    end: @Composable () -> Unit,
) {
    Layout(contents = listOf(line, end)) { (lines, ends), constraints ->
        val gap = InboxTokens.endGap.roundToPx()
        val width = constraints.maxWidth
        val trailing = ends.single().measure(constraints.copy(minWidth = 0, minHeight = 0))
        val roomy = (InboxTokens.leastLineWidth * fontScale.coerceAtLeast(1f)).roundToPx()
        val least = min(lines.single().maxIntrinsicWidth(Constraints.Infinity), roomy)
        val beside = least + gap + trailing.width <= width
        val room = if (beside) width - gap - trailing.width else width
        val words = lines.single().measure(Constraints(minWidth = room, maxWidth = room))

        val lineHeight = if (beside) max(words.height, trailing.height) else words.height
        val endTop =
            if (beside) {
                Alignment.CenterVertically.align(trailing.height, lineHeight)
            } else {
                lineHeight + InboxTokens.wrappedGap.roundToPx()
            }
        layout(width, if (beside) lineHeight else endTop + trailing.height) {
            words.placeRelative(0, Alignment.CenterVertically.align(words.height, lineHeight))
            trailing.placeRelative(width - trailing.width, endTop)
        }
    }
}
