package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.rows.components.StripCard
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/** The stage this message reports, with [step] counting from one. */
public class ShipmentProgress(
    public val label: String,
    public val step: Int,
    public val total: Int,
) {
    init {
        require(total > 1 && step in 1..total)
    }
}

/**
 * The stage and [estimate] sit above the number and button. The optional [weekday] prefixes
 * the estimate where it fits. Tapping anywhere except the tracking button copies the number.
 */
@Composable
public fun ShipmentStrip(
    number: String,
    progress: ShipmentProgress?,
    copy: UiAction,
    track: UiAction,
    modifier: Modifier = Modifier,
    estimate: String? = null,
    weekday: String? = null,
) {
    StripCard(modifier) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = copy.label, onClick = copy.onClick),
        ) {
            val width = maxWidth / LocalDensity.current.fontScale.coerceAtLeast(1f)
            val detailSize = if (width < ReadTokens.shipmentRegularWidth) TypeScale.detail else ReadTokens.dateSize
            val hasSummary = progress != null || estimate != null
            Column(
                Modifier.padding(
                    start = StripTokens.start + StripTokens.glyphGap,
                    end = StripTokens.end,
                    top = if (hasSummary) Spacing.l else Spacing.s,
                    bottom = Spacing.s,
                ),
            ) {
                if (hasSummary) ShipmentSummary(progress, estimate, weekday, width, detailSize)
                ShipmentActions(number, copy.symbol, track, detailSize)
            }
        }
    }
}

@Composable
private fun ShipmentSummary(
    progress: ShipmentProgress?,
    estimate: String?,
    weekday: String?,
    width: Dp,
    detailSize: TextUnit,
) {
    val narrow = width < ReadTokens.shipmentWeekdayWidth
    FlowRow(
        Modifier.fillMaxWidth().padding(end = if (narrow) Spacing.xs else ReadTokens.dotsGap),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (progress != null) Stage(progress, width)
        if (estimate != null) {
            val showWeekday = weekday != null && (!narrow || progress == null)
            val label = if (showWeekday) "$weekday $estimate" else estimate
            Text(label, style = panelTextStyle(), fontSize = detailSize, color = OtusColors.text2)
        }
    }
}

@Composable
private fun Stage(
    progress: ShipmentProgress,
    width: Dp,
) {
    val compact = width < ReadTokens.shipmentRegularWidth
    val step =
        when {
            width < ReadTokens.shipmentWeekdayWidth -> ReadTokens.shipmentNarrowStep
            compact -> ReadTokens.shipmentCompactStep
            else -> ReadTokens.shipmentStep
        }
    Row(
        Modifier.padding(end = ReadTokens.dotsGap),
        horizontalArrangement = Arrangement.spacedBy(ReadTokens.dotsGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Milestones(progress, step, if (compact) ReadTokens.shipmentSmallDot else ReadTokens.shipmentDot)
        Text(
            progress.label,
            style = panelTextStyle(),
            fontSize = if (compact) TypeScale.label else StripTokens.titleSize,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun ShipmentActions(
    number: String,
    icon: DrawableResource?,
    track: UiAction,
    detailSize: TextUnit,
) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(StripTokens.gap, Alignment.End),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        TrackingNumber(number, icon, detailSize, Modifier.weight(1f))
        StripButton(track.label, track.symbol, Sizes.chipHeight, track.onClick, maxLabelWidth = Dp.Unspecified)
    }
}

@Composable
private fun TrackingNumber(
    number: String,
    icon: DrawableResource?,
    detailSize: TextUnit,
    modifier: Modifier,
) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StripTokens.glyphGap),
    ) {
        Text(
            number,
            Modifier.weight(1f, fill = false),
            style = panelTextStyle(),
            fontSize = detailSize,
            color = OtusColors.text2,
        )
        if (icon != null) {
            CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                Symbol(icon, size = ReadTokens.shipmentCopySize)
            }
        }
    }
}

@Composable
private fun Milestones(
    progress: ShipmentProgress,
    step: Dp,
    dot: Dp,
) {
    val filled = OtusColors.text1
    val empty = OtusColors.text3
    Canvas(Modifier.size(step * (progress.total - 1) + dot, dot)) {
        val radius = size.height / 2
        val stroke = ReadTokens.shipmentStroke.toPx()
        val gap = (size.width - size.height) / (progress.total - 1)
        val direction = if (layoutDirection == LayoutDirection.Rtl) -1 else 1
        val start = if (direction == 1) radius else size.width - radius
        repeat(progress.total) { index ->
            val center = Offset(start + direction * gap * index, radius)
            val done = index < progress.step
            if (index > 0) {
                val left = center.copy(x = center.x - direction * (gap - radius))
                val right = center.copy(x = center.x - direction * radius)
                drawLine(if (done) filled else empty, left, right, stroke)
            }
            if (done) {
                drawCircle(filled, radius, center)
            } else {
                drawCircle(empty, radius - stroke / 2, center, style = Stroke(stroke))
            }
        }
    }
}
