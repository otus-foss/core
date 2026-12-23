package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens

/** The blocks of a day, and the day an invite unfolds into. */
internal object DayTokens {
    /** The bar in the color of the calendar a line or a block belongs to. */
    val barWidth: Dp = 3.dp

    /** A block's corner, its bar's insets, and the room before and above its text. */
    val blockRadius: Dp = CornerTokens.small
    val blockInset: Dp = 4.dp
    val blockTextStart: Dp = 16.dp
    val blockTextTop: Dp = 7.dp
    val blockTitleLine: TextUnit = 20.sp
    val blockDetailLine: TextUnit = 16.sp

    /** The room after a block's text. */
    val blockTextEnd: Dp = 6.dp

    /** How much of the calendar's color a block's fill takes, less in a light theme, whose colors are stronger. */
    const val BLOCK_TINT: Float = 0.2f
    const val BLOCK_TINT_LIGHT: Float = 0.13f

    /** The dashed outline of a time that is only proposed. */
    val proposedBorder: Dp = 1.5.dp
    val dash: Dp = 5.dp
    val dashGap: Dp = 4.dp

    /** The unfolding day: one hour, and how much of it shows at once, less on a short screen. */
    val hourHeight: Dp = 62.dp
    val dayMaxHeight: Dp = 396.dp

    /** Where its blocks start after the hour labels, their end inset, and the gap between two. */
    val blockStart: Dp = 62.dp
    val hourLabelStart: Dp = StripTokens.start + StripTokens.glyphGap
    val blockEnd: Dp = 10.dp
    val blockGap: Dp = Spacing.xs

    /** The least height of one of its blocks that still fits a title. */
    val blockMinHeight: Dp = 28.dp
}
