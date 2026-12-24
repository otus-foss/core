package com.otusfoss.core.designsystem.theme.tokens.feedback

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/**
 * An empty state: its inset from the page's edges, the widest its text gets, its symbol, the gap between its
 * parts, the line of its description, and the room beside its button's label.
 */
internal object EmptyStateTokens {
    val inset: Dp = Spacing.gutter
    val maxWidth: Dp = 320.dp
    val iconSize: Dp = 48.dp
    val itemGap: Dp = 8.dp
    val descriptionLineHeight: TextUnit = 20.sp
    val buttonInset: Dp = 18.dp
}
