package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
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

/**
 * The [status] and [estimate] sit above the number and button, all in one text size so weight and
 * color alone carry the hierarchy. The optional [weekday] prefixes the estimate where it fits.
 * The parcel's earlier [updates], newest first, list between them; tapping one turns to its mail.
 * Tapping anywhere else except the tracking button copies the number.
 */
@Composable
public fun ShipmentStrip(
    number: String,
    status: String?,
    copy: UiAction,
    track: UiAction,
    modifier: Modifier = Modifier,
    estimate: String? = null,
    weekday: String? = null,
    updates: List<ShipmentUpdate> = emptyList(),
) {
    StripCard(modifier) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = copy.label, onClick = copy.onClick),
        ) {
            val width = maxWidth / LocalDensity.current.fontScale.coerceAtLeast(1f)
            val textSize = if (width < ReadTokens.shipmentRegularWidth) TypeScale.detail else TypeScale.label
            val hasSummary = status != null || estimate != null
            Column(
                Modifier.padding(
                    start = StripTokens.start + StripTokens.glyphGap,
                    end = StripTokens.end,
                    top = if (hasSummary) Spacing.l else Spacing.s,
                    bottom = Spacing.s,
                ),
            ) {
                if (hasSummary) ShipmentSummary(status, estimate, weekday, width, textSize)
                if (updates.isNotEmpty()) ShipmentUpdates(updates, textSize, summaryEnd(width))
                ShipmentActions(number, copy.symbol, track, textSize)
            }
        }
    }
}

@Composable
private fun ShipmentSummary(
    status: String?,
    estimate: String?,
    weekday: String?,
    width: Dp,
    textSize: TextUnit,
) {
    val narrow = width < ReadTokens.shipmentWeekdayWidth
    FlowRow(
        Modifier.fillMaxWidth().padding(end = summaryEnd(width)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (status != null) {
            Text(
                status,
                Modifier.padding(end = ReadTokens.dotsGap),
                style = panelTextStyle(),
                fontSize = textSize,
                fontWeight = FontWeight.SemiBold,
            )
        }
        if (estimate != null) {
            val showWeekday = weekday != null && (!narrow || status == null)
            val label = if (showWeekday) "$weekday $estimate" else estimate
            Text(label, style = panelTextStyle(), fontSize = textSize, color = OtusColors.text2)
        }
    }
}

/** Where the summary's text ends, so the update dates line up under the estimate. */
private fun summaryEnd(width: Dp): Dp = if (width < ReadTokens.shipmentWeekdayWidth) Spacing.xs else ReadTokens.dotsGap

@Composable
private fun ShipmentActions(
    number: String,
    icon: DrawableResource?,
    track: UiAction,
    textSize: TextUnit,
) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(StripTokens.gap, Alignment.End),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        TrackingNumber(number, icon, textSize, Modifier.weight(1f))
        StripButton(track.label, track.symbol, Sizes.chipHeight, track.onClick, maxLabelWidth = Dp.Unspecified)
    }
}

@Composable
private fun TrackingNumber(
    number: String,
    icon: DrawableResource?,
    textSize: TextUnit,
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
            fontSize = textSize,
            color = OtusColors.text2,
        )
        if (icon != null) {
            CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                Symbol(icon, size = ReadTokens.shipmentCopySize)
            }
        }
    }
}
