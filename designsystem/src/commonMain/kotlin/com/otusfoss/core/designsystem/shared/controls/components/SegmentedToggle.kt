package com.otusfoss.core.designsystem.shared.controls.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.controlColors
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlin.math.roundToInt

/**
 * A row of [options] in one track, one of them [selected] with a pill in the accent, such as
 * Copy from and Copy to; none while [selected] is -1. The pill slides to a new selection, easing
 * in and out at the user's animation speed. The segments are equally wide. Each label stays on one
 * line at [fontSize], so where one does not fit, each segment takes its label's share of the width.
 * [height] is the track's, such as
 * [com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens.segmentHeight] in a filter panel.
 * [track] fills the track and the unselected segments: the color of a control on what it lies on,
 * or none inside a bar.
 */
@Composable
public fun SegmentedToggle(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = TextUnit.Unspecified,
    height: Dp = ControlTokens.toggleHeight,
    track: Color = controlColors().fill,
) {
    val position by animateFloatAsState(
        selected.coerceAtLeast(0).toFloat(),
        motionTween(MotionSpeed.Normal, MotionCurve.Standard),
        label = "Segment pill",
    )
    Layout(
        content = {
            Box(if (selected < 0) Modifier else Modifier.background(OtusColors.accentDark, CircleShape))
            options.forEachIndexed { index, option ->
                Segment(option, index == selected, fontSize) { onSelect(index) }
            }
        },
        modifier =
            modifier
                .fillMaxWidth()
                .height(height)
                .clip(CircleShape)
                .background(track)
                .padding(ControlTokens.toggleInset)
                .selectableGroup(),
        measurePolicy = SegmentMeasurePolicy { position },
    )
}

@Composable
private fun Segment(
    label: String,
    chosen: Boolean,
    fontSize: TextUnit,
    onSelect: () -> Unit,
) {
    val color by animateColorAsState(
        if (chosen) OtusColors.onAccent else OtusColors.text2,
        motionTween(MotionSpeed.Normal, MotionCurve.Standard),
        label = "Segment label",
    )
    Box(
        Modifier.clip(CircleShape).selectable(chosen, role = Role.Tab, onClick = onSelect),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = panelTextStyle(),
            color = color,
            fontSize = fontSize,
            fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Places the pill, the first child, under the segment at [position], or between two while it slides. */
private class SegmentMeasurePolicy(
    private val position: () -> Float,
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints,
    ): MeasureResult {
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val segments = measurables.drop(1)
        val labels = segments.map { it.maxIntrinsicWidth(height).coerceAtLeast(1) }
        val fits = labels.max() <= width / segments.size
        val shares = labels.map { if (fits) 1f / segments.size else it / labels.sum().toFloat() }
        val edges = shares.runningFold(0f, Float::plus).map { (it * width).roundToInt() }
        val left = edges.at(position())
        val pill = measurables.first().measure(Constraints.fixed(edges.at(position() + 1) - left, height))
        val placeables =
            segments.mapIndexed { index, segment ->
                segment.measure(Constraints.fixed(edges[index + 1] - edges[index], height))
            }
        return layout(width, height) {
            pill.placeRelative(left, 0)
            placeables.forEachIndexed { index, segment -> segment.placeRelative(edges[index], 0) }
        }
    }
}

/** The edge at [position], or the point between two edges that a fraction names. */
private fun List<Int>.at(position: Float): Int {
    val index = position.toInt().coerceIn(indices)
    return lerp(this[index], getOrElse(index + 1) { last() }, position - index)
}
