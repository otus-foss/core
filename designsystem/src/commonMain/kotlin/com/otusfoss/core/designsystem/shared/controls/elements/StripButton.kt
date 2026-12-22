package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource
import kotlin.math.max

/**
 * The outlined button at the end of a strip or banner, such as Unsubscribe or Show: a `bgRegular`
 * pill [height] tall with a `bgLight` border, an optional [icon], and a semibold label. It keeps a
 * 48 dp touch target. [maxLabelWidth] reserves space for the strip's text unless the button
 * can move to a line of its own.
 * [minWidth] keeps the pill one size while its label changes, with the label centered. In less room
 * the pill first gives up what [minWidth] adds, then its [icon], so its label stays whole.
 */
@Composable
internal fun StripButton(
    label: String,
    icon: DrawableResource?,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = 0.dp,
    maxLabelWidth: Dp = StripTokens.buttonLabelMaxWidth,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier
            .sizeIn(minWidth = Sizes.touchTarget, minHeight = Sizes.touchTarget)
            .clickable(interactions, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            Modifier.controlPressFeedback(interactions),
            shape = CircleShape,
            color = OtusColors.bgRegular,
            contentColor = OtusColors.text1,
            border = BorderStroke(Sizes.borderWidth, OtusColors.bgLight),
        ) {
            Layout(
                content = {
                    Text(
                        label,
                        Modifier.widthIn(max = maxLabelWidth),
                        style = panelTextStyle(),
                        fontSize = StripTokens.buttonTextSize,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (icon != null) Symbol(icon, size = StripTokens.buttonIconSize)
                },
                modifier = Modifier.heightIn(min = height).padding(horizontal = StripTokens.buttonPadding),
                measurePolicy = LabelFirst(minWidth - StripTokens.buttonPadding * 2),
            )
        }
    }
}

/**
 * A label with an optional symbol before it, centered in [preferredWidth] or what both need. The
 * least width it reports is the label's own, and the symbol shows only where both fit.
 */
private data class LabelFirst(
    val preferredWidth: Dp,
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints,
    ): MeasureResult {
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val label = measurables.first().measure(loose)
        val symbol =
            measurables
                .getOrNull(1)
                ?.measure(loose)
                ?.takeIf { label.width + it.gapped(this) <= constraints.maxWidth }
        val content = label.width + (symbol?.gapped(this) ?: 0)
        val width = constraints.constrainWidth(max(content, preferredWidth.roundToPx()))
        val height = constraints.constrainHeight(max(label.height, symbol?.height ?: 0))
        val start = Alignment.CenterHorizontally.align(content, width, LayoutDirection.Ltr)
        return layout(width, height) {
            symbol?.placeRelative(start, Alignment.CenterVertically.align(symbol.height, height))
            label.placeRelative(start + content - label.width, Alignment.CenterVertically.align(label.height, height))
        }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
    ): Int = measurables.first().maxIntrinsicWidth(height)

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
    ): Int {
        val symbol = measurables.getOrNull(1)?.let { it.maxIntrinsicWidth(height) + StripTokens.glyphGap.roundToPx() }
        return max(measurables.first().maxIntrinsicWidth(height) + (symbol ?: 0), preferredWidth.roundToPx())
    }

    private fun Placeable.gapped(density: Density): Int = width + with(density) { StripTokens.glyphGap.roundToPx() }
}
