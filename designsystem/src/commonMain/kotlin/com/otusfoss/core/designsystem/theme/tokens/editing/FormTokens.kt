package com.otusfoss.core.designsystem.theme.tokens.editing

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/** Form rows: a label column beside a value, with a hairline below. */
internal object FormTokens {
    /** The label column of a message's header lines, such as To and Subject. */
    val compactLabelWidth: Dp = 56.dp
    val compactLabelGap: Dp = Spacing.xs

    /** A row of a form of its own, such as an event's, and its label column. */
    val rowHeight: Dp = 62.dp
    val labelWidth: Dp = 72.dp
    val labelGap: Dp = 8.dp
    val inset: Dp = Spacing.xs

    /** Keeps a switch further from the edge than a value box, whose outline may reach it. */
    val switchInset: Dp = 8.dp

    /** From this font scale on, a value has no room beside its label and goes below it. */
    const val STACK_FONT_SCALE: Float = 1.5f
    val stackedPadding: Dp = Spacing.s

    val hairlineWidth: Dp = Sizes.borderWidth

    val recipientGap: Dp = Spacing.s

    /** The least room left for the address being typed after the last recipient. */
    val minAddressWidth: Dp = 56.dp
}
