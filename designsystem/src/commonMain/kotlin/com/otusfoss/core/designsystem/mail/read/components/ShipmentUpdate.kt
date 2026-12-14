package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.fadeRight
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * An earlier mail about a shipment: what it reported, as its [label], the [date] it came, and
 * whether its page is [shown]. [onShow] turns to its page.
 */
@Immutable
public class ShipmentUpdate(
    public val label: String,
    public val date: String,
    public val shown: Boolean,
    public val onShow: () -> Unit,
)

/**
 * The [updates] before the newest, newest first, a row each. Past [ReadTokens.SHIPMENT_UPDATE_ROWS]
 * the older ones fold into one "+N earlier" row, which turns to the newest of them and reads as
 * shown while any of them is; a single extra update gets its own row, which takes the same room.
 */
@Composable
internal fun ShipmentUpdates(
    updates: List<ShipmentUpdate>,
    textSize: TextUnit,
    endInset: Dp,
) {
    val rows = ReadTokens.SHIPMENT_UPDATE_ROWS
    val listed = if (updates.size > rows + 1) updates.take(rows) else updates
    val folded = updates.drop(listed.size)
    Column(Modifier.fillMaxWidth().padding(vertical = ReadTokens.shipmentUpdateGap)) {
        listed.forEach { UpdateRow(it.label, it.date, it.shown, textSize, endInset, it.onShow) }
        if (folded.isNotEmpty()) {
            val label = "+${folded.size} earlier"
            UpdateRow(label, date = null, folded.any { it.shown }, textSize, endInset, folded.first().onShow)
        }
    }
}

/** One update: its [label] fades out where it does not fit, ahead of its [date]; text1 while [shown]. */
@Composable
private fun UpdateRow(
    label: String,
    date: String?,
    shown: Boolean,
    textSize: TextUnit,
    endInset: Dp,
    onShow: () -> Unit,
) {
    val color by animateColorAsState(if (shown) OtusColors.text1 else OtusColors.text2, motionTween(MotionSpeed.Fast))
    var clipped by remember(label) { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = ReadTokens.shipmentUpdateHeight)
            .semantics { selected = shown }
            .clickable(role = Role.Button, onClickLabel = "Show this update", onClick = onShow)
            .padding(end = endInset),
        horizontalArrangement = Arrangement.spacedBy(ReadTokens.dotsGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            Modifier.weight(1f).fadeRight(clipped),
            color = color,
            fontSize = textSize,
            style = panelTextStyle(),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { clipped = it.hasVisualOverflow },
        )
        if (date != null) Text(date, color = color, fontSize = textSize, style = panelTextStyle(), maxLines = 1)
    }
}
