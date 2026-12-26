package com.otusfoss.core.designsystem.theme.tokens.rows

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens

/** Sizes of an entry, one mail or person in a list; see EntryRow. */
public object EntryTokens {
    /** Rounding of a selected entry where no other selected one touches it. */
    public val radius: Dp = CornerTokens.row

    /** Rounding where another selected entry sits right above or below. */
    public val innerRadius: Dp = CornerTokens.tiny

    /** The space between entries, small enough that selected ones read as one group. */
    public val gap: Dp = 2.dp

    public val avatarSize: Dp = 44.dp
    public val contentGap: Dp = 14.dp
    public val paddingHorizontal: Dp = 12.dp
    public val paddingVertical: Dp = 10.dp

    /** From an entry's start edge to halfway between its avatar and its text: where a tap selects it. */
    public val avatarSideWidth: Dp = paddingHorizontal + avatarSize + contentGap / 2

    /** Above and below an entry in the taller EntrySize.Comfortable. */
    public val comfortablePaddingVertical: Dp = 14.dp

    public val titleSize: TextUnit = 16.sp
    public val titleLineHeight: TextUnit = 22.sp
    public val detailSize: TextUnit = 14.sp
    public val detailLineHeight: TextUnit = 20.sp

    /** Between the lines of an entry. */
    public val lineGap: Dp = 2.dp
}
