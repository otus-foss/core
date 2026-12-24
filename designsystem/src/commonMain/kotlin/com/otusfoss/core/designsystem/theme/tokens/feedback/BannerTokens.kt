package com.otusfoss.core.designsystem.theme.tokens.feedback

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/** A one-line banner above a list. [end] is the room around its last button, so their corners stay concentric. */
internal object BannerTokens {
    val height: Dp = 52.dp
    val radius: Dp = height / 2
    val start: Dp = Spacing.xl
    val end: Dp = Spacing.s
    val gap: Dp = Spacing.l
    val buttonHeight: Dp = height - end * 2
}
