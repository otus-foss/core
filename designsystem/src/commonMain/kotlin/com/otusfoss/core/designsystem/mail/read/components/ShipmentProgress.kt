package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.rows.components.StripCard
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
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

/** Tapping anywhere on the card except the tracking button copies the number. */
@Composable
public fun ShipmentStrip(
    number: String,
    progress: ShipmentProgress?,
    copy: UiAction,
    track: UiAction,
    modifier: Modifier = Modifier,
    estimate: String? = null,
) {
    StripCard(modifier) {
        FlowRow(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClickLabel = copy.label, onClick = copy.onClick)
                .padding(
                    start = StripTokens.start + StripTokens.glyphGap,
                    end = StripTokens.end,
                    top = StripTokens.glyphGap,
                    bottom = StripTokens.glyphGap,
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                Modifier.heightIn(min = Sizes.touchTarget).padding(end = StripTokens.gap),
                verticalArrangement = Arrangement.Center,
            ) {
                if (progress != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(StripTokens.gap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Milestones(progress)
                        Text(progress.label, style = panelTextStyle(), fontWeight = FontWeight.SemiBold)
                    }
                }
                if (estimate != null) {
                    Text(estimate, style = panelTextStyle(), fontSize = TypeScale.detail)
                }
                TrackingNumber(number, copy.symbol)
            }
            StripButton(track.label, track.symbol, StripTokens.buttonHeight, track.onClick)
        }
    }
}

@Composable
private fun TrackingNumber(
    number: String,
    icon: DrawableResource?,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StripTokens.glyphGap),
    ) {
        Text(
            number,
            Modifier.weight(1f, fill = false),
            style = panelTextStyle(),
            fontSize = TypeScale.detail,
            color = OtusColors.text2,
        )
        if (icon != null) Symbol(icon, size = ReadTokens.thumbIconSize)
    }
}

@Composable
private fun Milestones(progress: ShipmentProgress) {
    val filled = OtusColors.text1
    val empty = OtusColors.text3
    val dot = ReadTokens.shipmentDot
    Canvas(Modifier.size(ReadTokens.shipmentStep * (progress.total - 1) + dot, dot)) {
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
