package com.otusfoss.core.designsystem.theme.tokens.editing

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens

/** Form rows, a label column beside a value, and the labelled boxes of text fields. */
internal object FormTokens {
    /** The label column of a message's header lines, such as To and Subject. */
    val compactLabelWidth: Dp = 60.dp

    /** A row of a form of its own, such as an event's, and its label column. */
    val rowHeight: Dp = 54.dp
    val labelWidth: Dp = 72.dp
    val labelGap: Dp = Spacing.l

    /** From this font scale on, a value has no room beside its label and goes below it. */
    const val STACK_FONT_SCALE: Float = 1.5f
    val stackedPadding: Dp = Spacing.s

    /** A text field's box, its inset, the gap to the label above it, and the label's height. */
    val fieldHeight: Dp = 56.dp
    val fieldInset: Dp = Spacing.xl
    val fieldGap: Dp = Spacing.s
    val fieldLabelHeight: Dp = 20.dp

    /** The corners of a field that opens a choice. */
    val pickerRadius: Dp = CornerTokens.row

    val recipientGap: Dp = Spacing.s

    /** The chevron of a line that folds people away. */
    val unfoldIconSize: Dp = 16.dp

    /** The least room left for the address being typed after the last recipient. */
    val minAddressWidth: Dp = 56.dp
}
