package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens

/** The invite card above the read view's action bar. The day it unfolds into is in [DayTokens]. */
internal object InviteTokens {
    /** One line of the invite's text, and the gap between two. */
    val lineHeight: TextUnit = 20.sp
    val lineGap: Dp = Spacing.xs

    /** The bar before the line that says how the invite fits into the day. */
    val barHeight: Dp = 16.dp

    /** The calendar's dot. */
    val calendarDot: Dp = 8.dp

    /** The answers: their inset from the card, the gap between them, and the padding in each. */
    val answerInset: Dp = 10.dp
    val answerGap: Dp = Spacing.s
    val answerPadding: Dp = 8.dp

    /** Below these card widths, at the user's text size, the answers step down a size, then stack. */
    val answerRegularWidth: Dp = 336.dp
    val answerRowWidth: Dp = 240.dp
}
