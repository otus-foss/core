package com.otusfoss.core.designsystem.shared.forms.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * One line of a form: [label] in `text2` in its column, the [content] beside it, and a hairline
 * below while [divided], which a form's last row turns off. A [topAligned] row, one that wraps,
 * keeps its label beside its first line. [style] sets the sizes; see [FormRowStyle].
 *
 * Screen readers skip the label, so whatever is in [content] names itself, such as a field or a
 * [ValueButton][com.otusfoss.core.designsystem.shared.settings.elements.ValueButton] with a
 * description.
 */
@Composable
public fun FormRow(
    label: String,
    modifier: Modifier = Modifier,
    style: FormRowStyle = FormRowStyle.Compact,
    divided: Boolean = true,
    topAligned: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale
    val frame =
        modifier
            .fillMaxWidth()
            .heightIn(min = style.minHeight)
            .bottomHairline(divided)
            .padding(horizontal = style.inset)
    val values = Arrangement.spacedBy(style.labelGap)
    if (style.followsTextSize && fontScale >= FormTokens.STACK_FONT_SCALE) {
        Column(frame.padding(vertical = FormTokens.stackedPadding), verticalArrangement = Arrangement.Center) {
            FormLabel(label)
            Row(
                horizontalArrangement = values,
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
        return
    }
    val columnScale = if (style.followsTextSize) fontScale else 1f
    Row(
        frame,
        horizontalArrangement = values,
        verticalAlignment = if (topAligned) Alignment.Top else Alignment.CenterVertically,
    ) {
        FormLabel(label, Modifier.heightIn(min = style.minHeight).widthIn(min = style.labelWidth * columnScale))
        content()
    }
}

@Composable
private fun FormLabel(
    label: String,
    modifier: Modifier = Modifier,
) {
    // The value names itself, so the label is not read twice.
    Box(modifier.clearAndSetSemantics {}, contentAlignment = Alignment.CenterStart) {
        Text(label, style = panelTextStyle(), color = OtusColors.text2)
    }
}

private fun Modifier.bottomHairline(shown: Boolean): Modifier =
    drawBehind {
        if (!shown) return@drawBehind
        val width = FormTokens.hairlineWidth.toPx()
        val y = size.height - width / 2
        drawLine(OtusColors.bgLight, Offset(0f, y), Offset(size.width, y), width)
    }
