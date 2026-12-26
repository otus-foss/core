package com.otusfoss.core.designsystem.theme.tokens.rows

import androidx.compose.ui.unit.dp

internal object SwipeTokens {
    /** Drag distance past which releasing runs the revealed action. The same drag is needed every time. */
    val threshold = 96.dp

    /** Space between the row's edge and what it uncovers: the icon alone, then the word beside it. */
    val iconInset = 10.dp
    val inset = 12.dp

    /** Space between the word and the icon. */
    val gap = 8.dp

    /** Rounding of a swiped row on the side that reveals its action. */
    val rowRadius = 14.dp

    /** Size of the icon before the threshold, as a share of its full size. */
    const val ICON_START_SCALE = 0.82f

    /** Opacity of the text-colored flash over the accent when a release commits. */
    const val FLASH_ALPHA = 0.24f

    /** How long a dismissed row that its list keeps may stay away, measured from the end of its slide. */
    const val DISMISS_RESTORE_MILLIS = 1_000L
}
