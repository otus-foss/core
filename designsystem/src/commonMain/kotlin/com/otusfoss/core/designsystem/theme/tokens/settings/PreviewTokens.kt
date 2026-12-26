package com.otusfoss.core.designsystem.theme.tokens.settings

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens

/** A [com.otusfoss.core.designsystem.shared.settings.components.PreviewCard]. */
public object PreviewTokens {
    public val radius: Dp = CornerTokens.page
    public val inset: Dp = 16.dp

    /** Between the card's title and its preview. */
    public val gap: Dp = 14.dp

    /** Between the cards of a page. */
    public val cardGap: Dp = 10.dp

    /** Around a preview that stands in a sheet by itself. */
    public val sheetInset: Dp = 28.dp
    public val sheetTop: Dp = 12.dp
    public val sheetBottom: Dp = 20.dp
}
