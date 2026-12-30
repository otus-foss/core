package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/** The invitation in the card above a mail's action bar. The day it opens is in [DayTokens]. */
internal object InviteTokens {
    /** Between two lines of the invite's text, and below the last one. */
    val lineGap: Dp = Spacing.xs
    val linesBottom: Dp = Spacing.l

    /** The row that picks a calendar: its height, dot, chevron, and the gap between them. */
    val calendarHeight: Dp = 44.dp
    val calendarDot: Dp = 10.dp
    val calendarChevron: Dp = 16.dp
    val calendarGap: Dp = 8.dp

    /** The answers: their inset from the card, the gap between them, and the padding in each. */
    val answerInset: Dp = 8.dp
    val answerGap: Dp = 8.dp
    val answerPadding: Dp = 8.dp

    /** Below these card widths, at the user's text size, the answers step down a size, then stack. */
    val answerRegularWidth: Dp = 336.dp
    val answerRowWidth: Dp = 240.dp
}
