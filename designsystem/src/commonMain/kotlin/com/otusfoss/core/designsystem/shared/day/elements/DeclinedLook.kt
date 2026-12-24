package com.otusfoss.core.designsystem.shared.day.elements

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.otusfoss.core.designsystem.theme.colors.OtusAlpha
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens

/** How much of the look of a [declined] event shows, from 0 to 1. It follows a changed answer. */
@Composable
internal fun declinedShare(declined: Boolean): State<Float> =
    animateFloatAsState(if (declined) 1f else 0f, motionTween())

/** This text color, as muted as a declined event's words are at [share]. */
@Composable
internal fun Color.mutedBy(share: Float): Color = lerp(this, OtusColors.text3, share)

/** This mark of a calendar, as faint as a declined event's is at [share]. */
internal fun Color.faintBy(share: Float): Color = copy(alpha = alpha * (1f - share * (1f - OtusAlpha.DISABLED)))

/** Slanted lines across the whole area, for [drawSlantedLines]. */
internal fun CacheDrawScope.slantedLines(): Path {
    val gap = DayTokens.slantGap.toPx()
    val (width, height) = size
    return Path().apply {
        generateSequence(-height) { it + gap }.takeWhile { it < width }.forEach { x ->
            moveTo(x, height)
            lineTo(x + height, 0f)
        }
    }
}

/** The ground of a declined event at [share]: [lines] in its calendar's [color]. The caller clips them. */
internal fun DrawScope.drawSlantedLines(
    lines: Path,
    color: Color,
    share: Float,
) {
    if (share > 0f) drawPath(lines, color, DayTokens.SLANT_ALPHA * share, Stroke(DayTokens.slantWidth.toPx()))
}
