package com.otusfoss.core.designsystem.shared.forms.elements

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/**
 * How a [FormRow] is laid out: at least [minHeight] tall, [inset] from both sides, with a label
 * column at least [labelWidth] wide and [labelGap] between it and the value. With
 * [followsTextSize] the column grows with the font scale, so values stay aligned, and at large
 * text the value goes below its label. Change a preset with `copy`, such as `labelWidth = 0.dp`
 * for a row whose label takes only its own width.
 */
@Immutable
public data class FormRowStyle(
    public val minHeight: Dp,
    public val labelWidth: Dp,
    public val labelGap: Dp,
    public val inset: Dp,
    public val followsTextSize: Boolean,
) {
    public companion object {
        /** The header lines of a message being written, one touch target tall. */
        public val Compact: FormRowStyle =
            FormRowStyle(
                minHeight = Sizes.touchTarget,
                labelWidth = FormTokens.compactLabelWidth,
                labelGap = FormTokens.compactLabelGap,
                inset = PageTokens.textInset,
                followsTextSize = false,
            )

        /** A form of its own, such as an event's, with taller rows and a wider label column. */
        public val Regular: FormRowStyle =
            FormRowStyle(
                minHeight = FormTokens.rowHeight,
                labelWidth = FormTokens.labelWidth,
                labelGap = FormTokens.labelGap,
                inset = FormTokens.inset,
                followsTextSize = true,
            )
    }
}
