package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.overlays.ChoiceSheetTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * The rows of a [ChoiceSheet], each group a rounded card. When the options change, new rows grow
 * in downward, removed rows shrink away, and a row that starts or ends a group eases its corners
 * and the gap above it, so groups split and merge in place. Indented rows step the card in.
 * [style] marks the selected row. Every animation follows the Animations speed.
 */
@Composable
internal fun <T> ChoiceList(
    placed: List<PlacedChoice<T>>,
    selected: T,
    row: (T) -> ChoiceRow,
    style: PickStyle = PickStyle.Fill,
    onSelect: (T) -> Unit,
) {
    val shown = rememberShownChoices(placed)
    val enter = motionTween<Float>(MotionSpeed.Normal, MotionCurve.Enter)
    val exit = motionTween<Float>(MotionSpeed.Fast, MotionCurve.Exit)
    val grow = motionTween<IntSize>(MotionSpeed.Normal, MotionCurve.Standard)
    // A leaving row is no longer an option, so it keeps the look it had: [row] may not know it.
    val looks = remember { mutableMapOf<Any?, ChoiceRow>() }
    val rows =
        shown.map { entry ->
            if (entry.leaving) looks.getValue(entry.choice.option) else row(entry.choice.option)
        }
    SideEffect {
        looks.clear()
        looks.putAll(shown.map { it.choice.option }.zip(rows))
    }
    val indents = rows.map { ChoiceSheetTokens.nestStep * it.indent }
    Column {
        shown.forEachIndexed { index, entry ->
            key(entry.choice.option) {
                AnimatedVisibility(
                    entry.visible,
                    enter = expandVertically(grow) + fadeIn(enter),
                    exit = shrinkVertically(grow) + fadeOut(exit),
                ) {
                    val group = entry.choice.group
                    val sameGroup = { at: Int -> shown.getOrNull(at)?.choice?.group == group }
                    val option = entry.choice.option
                    ChoiceSlot(
                        indents[index],
                        above = indents.getOrNull(index - 1)?.takeIf { sameGroup(index - 1) },
                        below = indents.getOrNull(index + 1)?.takeIf { sameGroup(index + 1) },
                        gapAbove = index > 0,
                        filled = option == selected && style == PickStyle.Fill,
                    ) {
                        ChoiceOption(
                            rows[index],
                            PickMark(option == selected, style = style),
                            first = !sameGroup(index - 1),
                        ) { onSelect(option) }
                    }
                }
            }
        }
    }
}

/**
 * One row's piece of its group's card, stepped in by [indent]. [above] and [below] are the
 * indents of the rows next to it in the same group, or null at the group's ends. Outer corners are
 * rounded; where the row next to it reaches further out, the corner curves the other way, so a
 * nested run reads as one stepped card. A [filled] row fills its curves too.
 */
@Composable
private fun ChoiceSlot(
    indent: Dp,
    above: Dp?,
    below: Dp?,
    gapAbove: Boolean,
    filled: Boolean,
    content: @Composable () -> Unit,
) {
    val spec = motionTween<Dp>()
    val radius = SheetTokens.rowRadius
    val topEnd by animateDpAsState(if (above == null) radius else 0.dp, spec)
    val bottomEnd by animateDpAsState(if (below == null) radius else 0.dp, spec)
    val topStart by animateDpAsState(outerCorner(indent, above), spec)
    val bottomStart by animateDpAsState(outerCorner(indent, below), spec)
    val topCurve by animateDpAsState(innerCorner(indent, above), spec)
    val bottomCurve by animateDpAsState(innerCorner(indent, below), spec)
    val gap by animateDpAsState(if (above == null && gapAbove) ChoiceSheetTokens.groupGap else 0.dp, spec)
    val fill = OtusColors.bgRegular
    // The inverted corners are part of the row, so they take its selected fill too.
    val curveFill by animateColorAsState(if (filled) OtusColors.selectedFill else fill, motionTween(MotionSpeed.Fast))
    Column {
        Spacer(Modifier.height(gap))
        Box(
            Modifier
                .fillMaxWidth()
                .drawBehind { invertedCorners(indent.toPx(), topCurve.toPx(), bottomCurve.toPx(), curveFill) }
                .padding(start = indent)
                .clip(SmoothCornerShape(topStart, topEnd, bottomEnd, bottomStart))
                .background(fill),
        ) { content() }
    }
}

/**
 * A start corner's radius: full at a group's end, and where the next row sits further in, as much as
 * the step allows.
 */
private fun outerCorner(
    indent: Dp,
    next: Dp?,
): Dp =
    when {
        next == null -> SheetTokens.rowRadius
        next > indent -> minOf(SheetTokens.rowRadius, (next - indent) / 2)
        else -> 0.dp
    }

/** The radius of the curve that joins this row to a neighbour reaching further out, or zero. */
private fun innerCorner(
    indent: Dp,
    next: Dp?,
): Dp = if (next != null && next < indent) minOf(SheetTokens.rowRadius, (indent - next) / 2) else 0.dp

/**
 * Fills the inverted corners left of [x]: the card colour between this row's start edge and the
 * wider row above or below, cut by a quarter circle, so the step curves inward.
 */
private fun DrawScope.invertedCorners(
    x: Float,
    top: Float,
    bottom: Float,
    color: Color,
) {
    if (top > 0f) {
        val corner =
            Path().apply {
                moveTo(x - top, 0f)
                lineTo(x, 0f)
                lineTo(x, top)
                arcTo(Rect(Offset(x - top, top), top), 0f, -QUARTER_TURN, false)
                close()
            }
        drawPath(corner, color)
    }
    if (bottom > 0f) {
        val corner =
            Path().apply {
                moveTo(x, size.height - bottom)
                lineTo(x, size.height)
                lineTo(x - bottom, size.height)
                arcTo(Rect(Offset(x - bottom, size.height - bottom), bottom), QUARTER_TURN, -QUARTER_TURN, false)
                close()
            }
        drawPath(corner, color)
    }
}

/** Degrees of the arc that rounds one corner. */
private const val QUARTER_TURN = 90f

/** A row on screen and whether it is arriving, staying, or leaving. */
private class ShownChoice<T>(
    val choice: PlacedChoice<T>,
    val visible: MutableTransitionState<Boolean>,
    /** No longer among the options; it stays only until it has shrunk away. */
    val leaving: Boolean,
)

/**
 * [placed] plus the rows that just left, each where it was until it has shrunk away. A leaving row
 * joins the group of the row above it. Rows of the first layout appear without animating.
 */
@Composable
private fun <T> rememberShownChoices(placed: List<PlacedChoice<T>>): List<ShownChoice<T>> {
    val states = remember { mutableMapOf<Any?, MutableTransitionState<Boolean>>() }
    val previous = remember { arrayListOf<PlacedChoice<T>>() }
    val initial = states.isEmpty()
    val keys = placed.map { it.option }.toSet()
    placed.forEach { choice ->
        states.getOrPut(choice.option) { MutableTransitionState(initial) }.targetState = true
    }
    val leaving =
        previous.filter { it.option !in keys }.filter { gone ->
            val state = states[gone.option]
            state != null && !(state.isIdle && !state.currentState)
        }
    leaving.forEach { states.getValue(it.option).targetState = false }
    val merged =
        leaving.fold(placed) { list, gone ->
            val above = previous.take(previous.indexOf(gone)).lastOrNull { old -> list.any { it.option == old.option } }
            val at = above?.let { old -> list.indexOfFirst { it.option == old.option } + 1 } ?: 0
            val group = list.getOrNull(at - 1)?.group ?: list.getOrNull(at)?.group ?: gone.group
            list.take(at) + gone.copy(group = group) + list.drop(at)
        }
    SideEffect {
        previous.clear()
        previous.addAll(merged)
        states.keys.retainAll(merged.map { it.option }.toSet())
    }
    return merged.map { ShownChoice(it, states.getValue(it.option), leaving = it.option !in keys) }
}
