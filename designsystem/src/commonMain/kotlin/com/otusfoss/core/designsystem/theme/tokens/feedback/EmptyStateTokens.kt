package com.otusfoss.core.designsystem.theme.tokens.feedback

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** An empty state: its inset from the page edge, its symbol, the gap between its parts, and its text. */
internal object EmptyStateTokens {
    public val inset: Dp = 40.dp
    public val iconSize: Dp = 32.dp
    public val itemGap: Dp = 8.dp
    public val titleSize: TextUnit = TypeScale.title
    public val titleLineHeight: TextUnit = TypeScale.titleLineHeight
    public val descriptionSize: TextUnit = TypeScale.label
    public val descriptionLineHeight: TextUnit = 20.sp
}
