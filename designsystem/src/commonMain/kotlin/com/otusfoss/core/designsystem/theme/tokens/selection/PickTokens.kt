package com.otusfoss.core.designsystem.theme.tokens.selection

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Pick rows: the radio and checkbox marks, and the height of a row with a check or check circle. */
internal object PickTokens {
    public val markSize: Dp = 22.dp
    public val markStroke: Dp = 2.dp

    /** A row that fills while selected, or is marked with a check circle, and a folder in a sheet. */
    public val rowHeight: Dp = 56.dp

    /** From a row's top and bottom to its fill, and to what lies in it. */
    public val fillGap: Dp = 1.dp
    public val verticalPadding: Dp = 10.dp

    /** After a row's avatar or icon. */
    public val leadingGap: Dp = 14.dp

    /** The tick in a checkbox, and the box's corners. */
    public val tickSize: Dp = 16.dp
    public val markRadius: Dp = 6.dp

    /** A choice in a choice sheet, marked with a check at its end. */
    public val optionHeight: Dp = 52.dp
}
