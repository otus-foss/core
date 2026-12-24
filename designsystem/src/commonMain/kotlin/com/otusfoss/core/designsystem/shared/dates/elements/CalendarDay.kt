package com.otusfoss.core.designsystem.shared.dates.elements

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * Plain calendar cell on a range band, which rounds at its ends and at the edges of a week, with its
 * endpoints in the accent. A [quiet] one is outside the shown month. One that is not [enabled] is dimmed
 * and ignores taps.
 */
@Composable
internal fun CalendarDay(
    label: String,
    description: String,
    selection: CalendarDaySelection,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    quiet: Boolean = false,
    onDoubleClick: (() -> Unit)? = null,
    monthLabel: String? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    val minimumHeight =
        with(LocalDensity.current) {
            maxOf(
                Sizes.touchTarget,
                TypeScale.bodyLineHeight.toDp() + CalendarTokens.monthLabelLineHeight.toDp() * 2 +
                    CalendarTokens.markerEdgeInset * 2,
            )
        }
    val shape = selection.rangeShape()
    Box(
        modifier
            .semantics {
                contentDescription = description
                selected = selection.inRange
            }.combinedClickable(
                interactionSource = interactions,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
                onDoubleClick = onDoubleClick,
            ).heightIn(min = minimumHeight)
            .padding(vertical = CalendarTokens.rangeInset)
            .background(
                when {
                    selection.endpoint -> OtusColors.accentDark
                    selection.inRange -> OtusColors.selectedFill
                    else -> Color.Transparent
                },
                shape,
            ).controlPressFeedback(interactions, shape)
            .padding(vertical = Spacing.iconGap),
        contentAlignment = Alignment.Center,
    ) {
        val style = panelTextStyle()
        val weight = if (selection.endpoint) FontWeight.SemiBold else FontWeight.Normal
        val color = if (selection.endpoint) OtusColors.onAccent else dayColor(enabled, quiet && !selection.inRange)
        Text(label, color = color, fontWeight = weight, style = style, maxLines = 1)
        if (monthLabel != null) {
            CalendarMonthLabel(monthLabel, if (selection.inRange) color else OtusColors.text2, style)
        }
    }
}

/** Eases as the shown month changes, so its days come forward as the others step back. */
@Composable
private fun dayColor(
    enabled: Boolean,
    quiet: Boolean,
): Color {
    val color by animateColorAsState(
        when {
            !enabled -> OtusColors.text3
            quiet -> OtusColors.text2
            else -> OtusColors.text1
        },
        motionTween(MotionSpeed.Fast),
        label = "Calendar day",
    )
    return color
}

@Composable
private fun CalendarMonthLabel(
    label: String,
    color: Color,
    style: TextStyle,
) {
    val height = with(LocalDensity.current) { CalendarTokens.monthLabelLineHeight.toDp() }
    val offset = with(LocalDensity.current) { (TypeScale.bodyLineHeight.toDp() + height) / 2 }
    Text(
        label,
        modifier = Modifier.offset(y = -offset).height(height),
        style = style.copy(fontSize = CalendarTokens.monthLabelSize, lineHeight = CalendarTokens.monthLabelLineHeight),
        color = color,
        maxLines = 1,
    )
}

internal data class CalendarDaySelection(
    val inRange: Boolean,
    val endpoint: Boolean,
    val connectsPrevious: Boolean = false,
    val connectsNext: Boolean = false,
)

private fun CalendarDaySelection.rangeShape(): Shape {
    val leading = if (connectsPrevious) 0.dp else CalendarTokens.endpointRadius
    val trailing = if (connectsNext) 0.dp else CalendarTokens.endpointRadius
    return SmoothCornerShape(topStart = leading, bottomStart = leading, topEnd = trailing, bottomEnd = trailing)
}
