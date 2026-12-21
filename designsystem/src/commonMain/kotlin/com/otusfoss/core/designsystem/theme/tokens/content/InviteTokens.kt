package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens

/** The invite card above the read view's action bar, and the day it unfolds into. */
internal object InviteTokens {
    /** The text's inset, matching the shipment card, and the height of one line of it. */
    val textStart: Dp = StripTokens.start + StripTokens.glyphGap
    val textEnd: Dp = 14.dp
    val textTop: Dp = 14.dp
    val lineHeight: TextUnit = 20.sp
    val lineGap: Dp = Spacing.xs

    /** The bar in the color of the calendar a line or a block belongs to. */
    val barWidth: Dp = 3.dp
    val barHeight: Dp = 16.dp

    /** The calendar's dot and the widest its name gets before it fades out. */
    val calendarDot: Dp = 8.dp
    val calendarNameMaxWidth: Dp = 120.dp

    /** The answers: their inset from the card, the gap between them, and the padding in each. */
    val answerInset: Dp = 10.dp
    val answerGap: Dp = Spacing.s
    val answerPadding: Dp = 8.dp

    /** Below these card widths, at the user's text size, the answers step down a size, then stack. */
    val answerRegularWidth: Dp = 336.dp
    val answerRowWidth: Dp = 240.dp

    /** The day: one hour, and how much of it shows at once, less on a short screen. */
    val hourHeight: Dp = 62.dp
    val dayMaxHeight: Dp = 396.dp

    /** Where the blocks start after the hour labels, their end inset, and the gap between two. */
    val blockStart: Dp = 62.dp
    val hourLabelStart: Dp = textStart
    val blockEnd: Dp = 10.dp
    val blockGap: Dp = Spacing.xs

    /** A block's corner, its insets, and the least height that still fits its title. */
    val blockRadius: Dp = CornerTokens.small
    val blockInset: Dp = 5.dp
    val blockTextStart: Dp = 16.dp
    val blockMinHeight: Dp = 24.dp
    val blockTitleLine: TextUnit = 17.sp
    val blockDetailLine: TextUnit = 15.sp

    /** How much of the calendar's color a block's fill takes. */
    const val BLOCK_TINT: Float = 0.2f

    /** The dashed outline of a time that is only proposed. */
    val proposedBorder: Dp = 1.5.dp
    val dash: Dp = 5.dp
    val dashGap: Dp = 4.dp
}
