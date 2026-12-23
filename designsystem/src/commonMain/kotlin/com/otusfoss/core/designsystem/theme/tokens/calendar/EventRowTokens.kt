package com.otusfoss.core.designsystem.theme.tokens.calendar

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/** Sizes of an event row; see EventRow. The time column and the bar grow with the text size. */
internal object EventRowTokens {
    public val height: Dp = 64.dp
    public val radius: Dp = CornerTokens.surface
    public val paddingHorizontal: Dp = PageTokens.textInset
    public val paddingVertical: Dp = 10.dp
    public val contentGap: Dp = 14.dp
    public val timeWidth: Dp = 44.dp
    public val barHeight: Dp = 40.dp
}
