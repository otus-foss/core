package com.otusfoss.core.designsystem.theme.tokens.feedback

import androidx.compose.ui.unit.dp

internal object RefreshTokens {
    /** Pull distance that triggers a refresh. The same drag is needed every time. */
    val threshold = 80.dp

    /** Room the content leaves for the indicator while refreshing. */
    val restOffset = 56.dp

    val indicatorSize = 40.dp
    val arcSize = 20.dp
    val strokeWidth = 2.dp

    /** Share of a full turn the arc covers at the threshold. */
    const val MAX_ARC = 0.8f

    /** Opacity of the indicator before the pull reaches the threshold. */
    const val ARMING_ALPHA = 0.7f
}
