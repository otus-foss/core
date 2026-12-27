package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import com.otusfoss.core.designsystem.shared.pages.components.ignoreTouches
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween

/**
 * The rows of a [ChoiceSheet]. When the [options] change, new rows grow in downward and removed rows
 * shrink away. Every animation follows the Animations speed.
 */
@Composable
internal fun <T> ChoiceList(
    options: List<T>,
    selected: T,
    row: (T) -> ChoiceRow,
    onSelect: (T) -> Unit,
) {
    val shown = rememberShownChoices(options)
    val enter = motionTween<Float>(MotionSpeed.Normal, MotionCurve.Enter)
    val exit = motionTween<Float>(MotionSpeed.Fast, MotionCurve.Exit)
    val grow = motionTween<IntSize>(MotionSpeed.Normal, MotionCurve.Standard)
    // A leaving row is no longer an option, so it keeps the look it had: [row] may not know it.
    val looks = remember { mutableMapOf<Any?, ChoiceRow>() }
    val rows = shown.map { if (it.leaving) looks.getValue(it.option) else row(it.option) }
    SideEffect {
        looks.clear()
        looks.putAll(shown.map { it.option }.zip(rows))
    }
    Column {
        shown.zip(rows).forEach { (choice, look) ->
            key(choice.option) {
                AnimatedVisibility(
                    choice.visible,
                    // A row on its way out takes no tap, on itself or on its button.
                    modifier = Modifier.ignoreTouches(choice.leaving),
                    enter = expandVertically(grow) + fadeIn(enter),
                    exit = shrinkVertically(grow) + fadeOut(exit),
                ) {
                    ChoiceOption(look, selected = choice.option == selected) {
                        if (!choice.leaving) onSelect(choice.option)
                    }
                }
            }
        }
    }
}

/** A row on screen and whether it is arriving, staying, or leaving. */
private class ShownChoice<T>(
    val option: T,
    val visible: MutableTransitionState<Boolean>,
    /** No longer among the options; it stays only until it has shrunk away. */
    val leaving: Boolean,
)

/**
 * [options] plus the ones that just left, each where it was until it has shrunk away. Rows of the
 * first layout appear without animating.
 */
@Composable
private fun <T> rememberShownChoices(options: List<T>): List<ShownChoice<T>> {
    val states = remember { mutableMapOf<Any?, MutableTransitionState<Boolean>>() }
    val previous = remember { arrayListOf<T>() }
    val initial = states.isEmpty()
    options.forEach { option -> states.getOrPut(option) { MutableTransitionState(initial) }.targetState = true }
    val current = options.toSet()
    val leaving =
        (previous - current).filter { gone ->
            val state = states[gone]
            state != null && !(state.isIdle && !state.currentState)
        }
    leaving.forEach { states.getValue(it).targetState = false }
    val merged =
        leaving.fold(options) { list, gone ->
            val above = previous.take(previous.indexOf(gone)).lastOrNull { it in list }
            val at = if (above == null) 0 else list.indexOf(above) + 1
            list.take(at) + gone + list.drop(at)
        }
    SideEffect {
        previous.clear()
        previous.addAll(merged)
        states.keys.retainAll(merged.toSet())
    }
    return merged.map { ShownChoice(it, states.getValue(it), leaving = it !in current) }
}
