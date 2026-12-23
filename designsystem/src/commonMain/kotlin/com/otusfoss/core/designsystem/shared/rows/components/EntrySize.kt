package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens

/** How much room an [EntryRow] leaves above and below. */
public enum class EntrySize(
    internal val paddingVertical: Dp,
) {
    Compact(EntryTokens.paddingVertical),
    Comfortable(EntryTokens.comfortablePaddingVertical),
}
