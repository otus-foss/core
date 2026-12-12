package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.rows.components.StripCard
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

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

/** The whole number copies on tap. At larger type sizes the tracking button moves below it. */
@Composable
public fun ShipmentStrip(
    carrier: String,
    number: String,
    progress: ShipmentProgress?,
    copy: UiAction,
    track: UiAction,
    modifier: Modifier = Modifier,
) {
    StripCard(modifier) {
        FlowRow(
            Modifier.fillMaxWidth().padding(
                start = StripTokens.start + StripTokens.glyphGap,
                end = StripTokens.start + StripTokens.glyphGap,
                top = StripTokens.start,
            ),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                carrier,
                Modifier.padding(end = StripTokens.gap),
                style = panelTextStyle(),
                fontSize = StripTokens.titleSize,
                fontWeight = FontWeight.SemiBold,
            )
            if (progress != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(StripTokens.gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Milestones(progress)
                    Text(progress.label, style = panelTextStyle(), color = OtusColors.text2, fontSize = TypeScale.label)
                }
            }
        }
        FlowRow(
            Modifier.fillMaxWidth().padding(
                start = StripTokens.start + StripTokens.glyphGap,
                end = StripTokens.end,
                bottom = StripTokens.glyphGap,
            ),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                Modifier
                    .heightIn(min = Sizes.touchTarget)
                    .clickable(role = Role.Button, onClick = copy.onClick)
                    .semantics { contentDescription = copy.label }
                    .padding(end = StripTokens.glyphGap),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(StripTokens.glyphGap),
            ) {
                Text(number, Modifier.weight(1f, fill = false), style = panelTextStyle(), fontSize = TypeScale.label)
                copy.symbol?.let { Symbol(it, size = StripTokens.buttonIconSize) }
            }
            StripButton(track.label, track.symbol, StripTokens.buttonHeight, track.onClick)
        }
    }
}

@Composable
private fun Milestones(progress: ShipmentProgress) {
    val filled = OtusColors.text1
    val empty = OtusColors.text3
    val dot = StripTokens.glyphGap
    Canvas(Modifier.size(StripTokens.iconSize * (progress.total - 1) + dot, dot)) {
        val radius = size.height / 2
        val stroke = Sizes.borderWidth.toPx()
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
