package com.otusfoss.core.designsystem.shared.forms.elements

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.FilterTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * How a [FormRow] is laid out: at least [minHeight] tall, [inset] from both sides, with a label
 * column at least [labelWidth] wide and [labelGap] between it and the value. With
 * [followsTextSize] the column grows with the font scale, so values stay aligned, and at large
 * text the value goes below its label. A [quietLabel] is `text3`, which reads only on the page
 * itself. Change a preset with `copy`, such as `labelWidth = 0.dp` for a row whose label takes only
 * its own width.
 */
@Immutable
public data class FormRowStyle(
    public val minHeight: Dp,
    public val labelWidth: Dp,
    public val labelGap: Dp,
    public val inset: Dp,
    public val followsTextSize: Boolean,
    public val labelSize: TextUnit = TypeScale.label,
    public val quietLabel: Boolean = false,
) {
    public companion object {
        /** The header lines of a message being written. */
        public val Compact: FormRowStyle =
            FormRowStyle(
                minHeight = FormTokens.rowHeight,
                labelWidth = FormTokens.compactLabelWidth,
                labelGap = FormTokens.labelGap,
                inset = PageTokens.textInset,
                followsTextSize = false,
            )

        /** A form of its own, such as an event's, with a wider label column that follows the text size. */
        public val Regular: FormRowStyle =
            FormRowStyle(
                minHeight = FormTokens.rowHeight,
                labelWidth = FormTokens.labelWidth,
                labelGap = FormTokens.labelGap,
                inset = PageTokens.textInset,
                followsTextSize = true,
                quietLabel = true,
            )

        /** A line of a gray card to type into, such as the From and To of a filter panel. */
        public val Card: FormRowStyle =
            FormRowStyle(
                minHeight = FilterTokens.cardLineHeight,
                labelWidth = FilterTokens.cardLabelWidth,
                labelGap = FormTokens.labelGap,
                inset = FilterTokens.cardInset,
                followsTextSize = false,
                labelSize = TypeScale.body,
            )
    }
}
