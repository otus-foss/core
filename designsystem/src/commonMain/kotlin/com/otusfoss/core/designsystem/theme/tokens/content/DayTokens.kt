package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens

/** The blocks of a day, and the day an invite unfolds into. */
internal object DayTokens {
    /** The bar in the color of the calendar a line or a block belongs to. */
    val barWidth: Dp = 3.dp

    /** A block's corner, its bar's insets, the room before and above its text, and the heights of its lines. */
    val blockRadius: Dp = CornerTokens.small
    val blockInset: Dp = 4.dp
    val blockTextStart: Dp = 16.dp
    val blockTextTop: Dp = 7.dp
    val blockTitleLine: TextUnit = 20.sp
    val blockDetailLine: TextUnit = 16.sp

    /** The same for a title that only fits a low block with its lines closer together. */
    val blockTightTop: Dp = 5.dp
    val blockTightLine: TextUnit = 18.sp

    /** The room after the text of any block. */
    val blockTextEnd: Dp = 6.dp

    /** A block narrower than this gives its title the room that the insets around its text take. */
    val narrowBlock: Dp = 48.dp
    val narrowTextGap: Dp = 2.dp
    val narrowTextEnd: Dp = 1.dp

    /** The insets and the detail line of a block in a card, which has more room. */
    val flatInset: Dp = Spacing.s
    val flatBarStart: Dp = 7.dp
    val flatTextStart: Dp = 18.dp
    val flatDetailLine: TextUnit = 18.sp

    /** How much of the calendar's color a block's fill takes, less in a light theme, whose colors are stronger. */
    const val BLOCK_TINT: Float = 0.2f
    const val BLOCK_TINT_LIGHT: Float = 0.13f

    /** The dashed outline of a time that is only proposed. */
    val proposedBorder: Dp = 1.5.dp
    val dash: Dp = 5.dp
    val dashGap: Dp = 4.dp

    /** The ground of a declined time: how much of the color its fill takes, and the slanted lines on it. */
    const val DECLINED_TINT: Float = 0.05f
    const val SLANT_ALPHA: Float = 0.14f
    val slantGap: Dp = 8.dp
    val slantWidth: Dp = 1.dp

    /** The unfolding day: one hour, and how much of it shows at once, less on a short screen. */
    val hourHeight: Dp = 62.dp
    val dayMaxHeight: Dp = 340.dp

    /** Where its blocks start after the hour labels, their end inset, and the gap between two. */
    val blockStart: Dp = 76.dp
    val hourLabelStart: Dp = 20.dp
    val blockEnd: Dp = Spacing.xl
    val blockGap: Dp = Spacing.xs

    /** The least height of one of its blocks that still fits a title. */
    val blockMinHeight: Dp = 28.dp
}
