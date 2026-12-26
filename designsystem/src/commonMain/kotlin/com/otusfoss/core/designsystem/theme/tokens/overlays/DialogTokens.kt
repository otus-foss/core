package com.otusfoss.core.designsystem.theme.tokens.overlays

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A centered popup that asks one thing; see ConfirmDialog. */
internal object DialogTokens {
    val maxWidth: Dp = 364.dp

    /** The least room between the popup and the screen's edges. */
    val margin: Dp = 24.dp

    /** Above the title; the other sides take [SheetTokens.inset]. */
    val top: Dp = 24.dp

    /** Below the title and the message, and what the buttons add to it. */
    val textGap: Dp = 8.dp
    val buttonsGap: Dp = 12.dp
    val messageLine: TextUnit = 20.sp
}
