package com.otusfoss.core.designsystem.shared.feedback.elements

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.feedback.RefreshTokens

/**
 * A circle for pull-to-refresh. Its arc grows with [progress], where 1 is the refresh threshold,
 * and becomes an indeterminate spinner while [refreshing]. It is a little faint until a release
 * would refresh.
 */
@Composable
public fun RefreshIndicator(
    progress: () -> Float,
    refreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val current by rememberUpdatedState(progress)
    val armed by remember { derivedStateOf { current() >= 1f } }
    val strength by animateFloatAsState(
        if (armed || refreshing) 1f else RefreshTokens.ARMING_ALPHA,
        motionTween(MotionSpeed.Quick),
        label = "Refresh indicator",
    )
    // Not a Surface: the hidden indicator rests over the panel and must not swallow its touches.
    Box(
        modifier
            .graphicsLayer { alpha = strength }
            .size(RefreshTokens.indicatorSize)
            .background(OtusColors.bgLight, CircleShape),
    ) {
        Crossfade(refreshing, animationSpec = motionTween(MotionSpeed.Quick)) { spinning ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    !spinning -> PullArc(progress)

                    // With instant animations nothing turns, so a full arc stands for the wait.
                    LocalMotionScale.current.isInfinite() -> PullArc({ 1f }, Modifier.progressSemantics())

                    else -> RefreshSpinner()
                }
            }
        }
    }
}

@Composable
private fun PullArc(
    progress: () -> Float,
    modifier: Modifier = Modifier,
) = Canvas(modifier.size(RefreshTokens.arcSize)) {
    val stroke = RefreshTokens.strokeWidth.toPx()
    drawArc(
        OtusColors.accentLight,
        startAngle = TOP,
        sweepAngle = progress().coerceIn(0f, 1f) * RefreshTokens.MAX_ARC * FULL_CIRCLE,
        useCenter = false,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        style = Stroke(stroke, cap = StrokeCap.Round),
    )
}

@Composable
private fun RefreshSpinner() =
    CircularProgressIndicator(
        Modifier.size(RefreshTokens.arcSize),
        color = OtusColors.accentLight,
        strokeWidth = RefreshTokens.strokeWidth,
    )

private const val TOP = -90f
private const val FULL_CIRCLE = 360f
