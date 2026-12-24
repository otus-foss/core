package com.otusfoss.core.designsystem.theme.tokens.selection

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens

internal object WheelTokens {
    val textSize: TextUnit = 20.sp
    val minTextSize: TextUnit = 12.sp
    val lineHeight: TextUnit = 28.sp

    /** How large a row off the center is beside the chosen one. */
    const val SIDE_SCALE: Float = 0.8f

    val rowHeight: Dp = 50.dp
    val rowGap: Dp = 4.dp

    /** Two rows on each side of the chosen one. */
    val height: Dp = rowHeight * 5

    /** The fill behind the chosen row, as wide as its column up to this. */
    val pillWidth: Dp = 120.dp
    val pillRadius: Dp = CornerTokens.button

    /** How much of the wheel fades out at its top and at its bottom. */
    const val FADE: Float = 0.1f
}
