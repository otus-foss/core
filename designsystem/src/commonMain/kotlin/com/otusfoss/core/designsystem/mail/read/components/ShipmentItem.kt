package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_local_shipping
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A parcel as a mail's [MailItem]: its [status], such as "Out for delivery", over when it comes, the
 * [estimate]. While [open], the parcel's earlier [updates], newest first, and the tracking [number]
 * show under it. Tapping an update turns to its mail, and tapping the number runs [copy], whose symbol
 * takes the accent once it is [copied].
 */
@Composable
public fun ShipmentItem(
    status: String,
    number: String,
    copy: UiAction,
    track: UiAction,
    open: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    estimate: String? = null,
    updates: List<ShipmentUpdate> = emptyList(),
    copied: Boolean = false,
) {
    Column(modifier.fillMaxWidth()) {
        MailItem(
            Res.drawable.symbol_local_shipping,
            status,
            detail = estimate,
            open = open,
            onClickLabel = if (open) "Hide the parcel's details" else "Show the parcel's details",
            onClick = onToggle,
        )
        Collapsible(open) {
            Column(Modifier.fillMaxWidth()) {
                if (updates.isNotEmpty()) ShipmentUpdates(updates)
                TrackingRow(number, copy, copied, track)
            }
        }
    }
}

/** The number with its copy symbol, and the button that opens tracking, which wraps when large text needs it. */
@Composable
private fun TrackingRow(
    number: String,
    copy: UiAction,
    copied: Boolean,
    track: UiAction,
) {
    val symbolColor by animateColorAsState(
        if (copied) OtusColors.accentLight else OtusColors.text2,
        motionTween(MotionSpeed.Fast),
    )
    FlowRow(
        Modifier
            .fillMaxWidth()
            .padding(start = itemTextStart, end = ReadTokens.lineEnd, bottom = ReadTokens.lineEnd),
        horizontalArrangement = Arrangement.spacedBy(StripTokens.gap, Alignment.End),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .clickable(onClickLabel = copy.label, role = Role.Button, onClick = copy.onClick)
                .heightIn(min = Sizes.touchTarget)
                .padding(vertical = Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(StripTokens.glyphGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                number,
                Modifier.weight(1f, fill = false),
                style = panelTextStyle(),
                color = OtusColors.text2,
                fontSize = ReadTokens.lineTextSize,
            )
            copy.symbol?.let {
                CompositionLocalProvider(LocalContentColor provides symbolColor) {
                    Symbol(it, size = ReadTokens.shipmentCopySize)
                }
            }
        }
        StripButton(
            track.label,
            track.symbol,
            ReadTokens.lineButtonHeight,
            track.onClick,
            maxLabelWidth = Dp.Unspecified,
            outlined = false,
        )
    }
}
