package com.otusfoss.core.designsystem.theme.tokens.rows

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A details table: its label column, the label text, and the row padding. */
internal object DetailsTableTokens {
    public val labelWidth: Dp = 56.dp
    public val labelSize: TextUnit = 13.sp
    public val padding: Dp = 8.dp

    /** A regular row, and its padding, which still leaves a button its whole touch target. */
    public val regularHeight: Dp = 60.dp
    public val regularPadding: Dp = 6.dp
    public val regularInset: Dp = 4.dp
}
