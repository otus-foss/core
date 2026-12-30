package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.day.components.DayMinutes
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.math.roundToInt

/** The part of this span of time on [day], or null when none of it is. */
internal fun ClosedRange<LocalDateTime>.minutesOn(day: LocalDate): DayMinutes? {
    val from = start.minuteOn(day)
    val until = endInclusive.minuteOn(day)
    return DayMinutes(from, until).takeIf { until > from }
}

/** A line around [time], which glides to where the time moves. */
@Composable
internal fun ProposedOutline(
    time: DayMinutes,
    modifier: Modifier,
) {
    val spec = motionTween<Dp>(MotionSpeed.Relaxed)
    val top by animateDpAsState(TimeGridTokens.edge + minutesHigh(time.start), spec)
    val tall by animateDpAsState(minutesHigh(time.end - time.start), spec)
    val shape = SmoothCornerShape(DayTokens.blockRadius)
    Box(
        modifier
            .offset { IntOffset(0, top.roundToPx()) }
            .height(tall)
            .strokeBorder(TimeGridTokens.outline, OtusColors.accentLight, shape),
    )
}

/**
 * Scrolls so that [time] shows with an hour above it, when a new one is not wholly in view. A view too
 * low for both shows less above, so that the end of [time] stays in view. The [covered] height at the
 * bottom does not count as in view.
 */
@Composable
internal fun RevealTime(
    time: DayMinutes?,
    day: LocalDate,
    scroll: ScrollState,
    covered: Dp,
) {
    val scale = LocalMotionScale.current
    val density = LocalDensity.current
    // A bar is measured after the first layout: look again once there is something covering the view.
    val isCovered = covered > 0.dp
    LaunchedEffect(day, time, isCovered) {
        if (time == null) return@LaunchedEffect
        val view = snapshotFlow { scroll.viewportSize }.first { it > 0 }
        val top = with(density) { (TimeGridTokens.edge + minutesHigh(time.start)).toPx() }
        val bottom = with(density) { (TimeGridTokens.edge + minutesHigh(time.end)).toPx() }
        val clear = view - with(density) { covered.toPx() }
        if (top >= scroll.value && bottom <= scroll.value + clear) return@LaunchedEffect
        val above =
            with(density) {
                (clear - (bottom - top)).coerceIn(TimeGridTokens.fade.toPx(), TimeGridTokens.hourHeight.toPx())
            }
        scroll.animateScrollTo(
            (top - above).roundToInt().coerceAtLeast(0),
            Motion.tween(MotionSpeed.Relaxed, scale = scale),
        )
    }
}
