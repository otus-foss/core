package com.otusfoss.core.designsystem.theme.tokens.overlays

import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens

internal object ChoiceSheetTokens {
    /** The handle's row, and the row of the title and the actions below it. */
    val handleRowHeight = 20.dp
    val headerHeight = 56.dp
    val optionPadding = Spacing.iconGap * 2

    /** An option's avatars: how far they overlap, and a column wide enough for two, so one is centered in it. */
    val avatar = 38.dp
    val avatarOverlap = 12.dp
    val avatarColumn = avatar * 2 - avatarOverlap
    val avatarPadding = 7.dp

    /** Around what follows the options, such as a note. */
    val belowGap = 12.dp

    /** An `IconChoice`'s padding around its icon and label, and the gap between them. */
    val iconChoicePadding = 16.dp
    val iconChoiceGap = 8.dp
    val iconChoiceRadius = CornerTokens.large

    /** A downward fling faster than this closes the sheet, wherever it is released. */
    val dismissVelocity = 600.dp

    /** Dragged further down than this share of its height, the sheet closes on release. */
    const val DISMISS_FRACTION = 0.25f
}
