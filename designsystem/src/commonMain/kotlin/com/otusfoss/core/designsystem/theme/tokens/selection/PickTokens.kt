package com.otusfoss.core.designsystem.theme.tokens.selection

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Pick rows: the radio and checkbox marks, and the height of a row with a check or check circle. */
internal object PickTokens {
    public val markSize: Dp = 22.dp
    public val markStroke: Dp = 2.dp

    /** A row that fills while selected, or is marked with a check circle, and a folder in a sheet. */
    public val rowHeight: Dp = 56.dp

    /** A choice in a choice sheet, marked with a check at its end. */
    public val optionHeight: Dp = 52.dp
}
