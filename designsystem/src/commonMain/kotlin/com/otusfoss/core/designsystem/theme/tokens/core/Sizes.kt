package com.otusfoss.core.designsystem.theme.tokens.core

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Sizes every component shares: touch targets, icons, outlines, and chips. */
public object Sizes {
    public val touchTarget: Dp = 48.dp
    public val iconSize: Dp = 20.dp
    public val borderWidth: Dp = 1.dp
    public val chipHeight: Dp = 36.dp

    /** How far a chip's touch target reaches past it, above and below. */
    public val chipOverhang: Dp = (touchTarget - chipHeight) / 2

    /** The dot of a color before the name it belongs to in a line of text, such as a calendar's. */
    public val colorDot: Dp = 8.dp

    /** The dot in a calendar's color before its name on a chip or in a choice. */
    public val calendarDot: Dp = 12.dp

    /**
     * One row of a folder list: in the sidebar, the move sheet, and settings. Rows follow each
     * other without gaps, so they are shorter than [touchTarget] to fit more folders on screen.
     */
    public val compactRowHeight: Dp = 36.dp
    public val edgeFade: Dp = 24.dp
}
