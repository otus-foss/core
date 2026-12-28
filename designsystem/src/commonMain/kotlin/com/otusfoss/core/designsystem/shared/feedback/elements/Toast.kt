package com.otusfoss.core.designsystem.shared.feedback.elements

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.feedback.ToastTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlin.math.ceil

/**
 * A short message in a pill, with an optional [action] at its end in the accent's text color. A ring
 * beside the action's label shows the [remaining] share of the toast's time; a toast without a timer
 * passes null and shows no ring. A [lifted] toast, one being dragged, draws a shade lighter.
 */
@Composable
public fun Toast(
    text: String,
    action: UiAction?,
    remaining: Float?,
    modifier: Modifier = Modifier,
    lifted: Boolean = false,
) {
    val fill by animateColorAsState(
        if (lifted) OtusColors.bgLight else OtusColors.bgDark,
        // Slow enough that lifting the whole toast reads as a gentle change, not a flash.
        motionTween(MotionSpeed.Normal),
        label = "Toast fill",
    )
    // A one-line toast is a pill; a longer text grows it to up to [ToastTokens.MAX_LINES] lines with
    // the same corners, and the action keeps the full height beside it.
    val shape = SmoothCornerShape(ToastTokens.height / 2)
    // A larger font fits fewer words on a line, so it gets more lines for the same message.
    val lines = ceil(ToastTokens.MAX_LINES * LocalDensity.current.fontScale).toInt()
    Row(
        modifier
            .heightIn(min = ToastTokens.height)
            .height(IntrinsicSize.Min)
            .background(fill, shape)
            .strokeBorder(Sizes.borderWidth, OtusColors.surfaceEdge, shape)
            .padding(start = ToastTokens.textInset, end = if (action == null) ToastTokens.textInset else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FadingText(
            text,
            Modifier.weight(1f).padding(vertical = ToastTokens.textPadding),
            maxLines = lines.coerceAtLeast(ToastTokens.MAX_LINES),
        )
        if (action != null) ToastButton(action, remaining, if (lifted) OtusColors.bgDark else OtusColors.bgLight)
    }
}

/** The action, with a touch area the toast's full height around its visible pill. */
@Composable
private fun ToastButton(
    action: UiAction,
    remaining: Float?,
    fill: Color,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        Modifier
            .fillMaxHeight()
            .clickable(
                interactions,
                indication = null,
                enabled = action.enabled,
                role = Role.Button,
                onClick = action.onClick,
            ).padding(ToastTokens.actionInset),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier
                .height(ToastTokens.height - ToastTokens.actionInset * 2)
                .controlPressFeedback(interactions)
                .background(fill, CircleShape)
                .padding(horizontal = ToastTokens.actionPadding),
            horizontalArrangement = Arrangement.spacedBy(ToastTokens.actionGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            remaining?.let { TimerRing(it) }
            Text(
                action.label,
                color = if (action.enabled) OtusColors.accentLight else OtusColors.text3,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                style = panelTextStyle(),
            )
        }
    }
}

/** An arc that shrinks from a full circle as the toast's time runs out. */
@Composable
private fun TimerRing(remaining: Float) {
    val color = OtusColors.accentLight
    Canvas(Modifier.size(ToastTokens.ringSize)) {
        val stroke = ToastTokens.ringStroke.toPx()
        drawArc(
            color,
            startAngle = -90f,
            sweepAngle = 360f * remaining.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}
