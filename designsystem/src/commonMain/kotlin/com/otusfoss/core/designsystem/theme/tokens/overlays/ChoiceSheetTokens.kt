package com.otusfoss.core.designsystem.theme.tokens.overlays

import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens

internal object ChoiceSheetTokens {
    val handleWidth = 36.dp
    val handleHeight = 4.dp
    val handleTop = 8.dp
    const val HANDLE_ALPHA = 0.55f

    /** The handle's row, and the row of the title and the actions below it. */
    val handleRowHeight = 20.dp
    val headerHeight = 56.dp
    val optionPadding = Spacing.iconGap * 2

    /** Around what follows the options, such as a note. */
    val belowGap = 12.dp

    /** An `IconChoice`'s padding around its icon and label, and the gap between them. */
    val iconChoicePadding = 12.dp
    val iconChoiceGap = 8.dp
    val iconChoiceRadius = CornerTokens.row

    /** A downward fling faster than this closes the sheet, wherever it is released. */
    val dismissVelocity = 600.dp

    /** Dragged further down than this share of its height, the sheet closes on release. */
    const val DISMISS_FRACTION = 0.25f
}
