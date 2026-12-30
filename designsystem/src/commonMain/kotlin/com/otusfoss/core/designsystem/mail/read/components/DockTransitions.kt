package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed

/**
 * The transition to [target] of a place on a [MailDock]. It runs by itself, but while a finger pulls the
 * card it stands at the finger's share of the way to [target].
 */
@Composable
internal fun <T> rememberDockTransition(
    target: T,
    label: String,
): Transition<T> {
    val pull = LocalDockPull.current
    val state = remember { SeekableTransitionState(target) }
    val transition = rememberTransition(state, label)
    if (pull?.held != null) {
        LaunchedEffect(pull, target) {
            if (target != state.currentState) snapshotFlow { pull.share }.collect { state.seekTo(it, target) }
        }
    } else {
        LaunchedEffect(target) {
            // A pull that went all the way back has nothing left to run.
            val back = target == state.currentState && state.fraction == 0f
            if (back) state.snapTo(target) else state.animateTo(target)
        }
    }
    return transition
}

/**
 * A spec for a [rememberDockTransition]. While a finger holds the card it is [linear][MotionCurve.Linear]
 * at the regular speed, since the finger sets the pace; else it is the design system's.
 */
internal fun <T> dockTween(
    held: Boolean,
    scale: Float,
    speed: MotionSpeed = MotionSpeed.Normal,
    curve: MotionCurve = MotionCurve.Standard,
    after: MotionSpeed? = null,
): TweenSpec<T> =
    if (held) {
        Motion.tween(speed, MotionCurve.Linear, after = after)
    } else {
        Motion.tween(speed, curve, scale, after)
    }

/** Whether a part sits in a [DockSlot] whose content is giving way to another. */
internal val LocalDockSwapping = compositionLocalOf { false }

/** A part of a [MailDock] that unfolds upward while [open], by itself or under a finger. */
@OptIn(ExperimentalAnimationApi::class)
@Composable
internal fun DockCollapsible(
    open: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val pull = LocalDockPull.current
    // Its slot counts the height of a part that comes or goes with a whole new content.
    val counted = !LocalDockSwapping.current
    val slot = remember { Any() }
    val scale = LocalMotionScale.current
    val held = pull?.held != null
    val transition = rememberDockTransition(open, "Dock part")
    transition.AnimatedVisibility(
        { it },
        modifier,
        enter =
            expandVertically(dockTween(held, scale), expandFrom = Alignment.Bottom) + fadeIn(dockTween(held, scale)),
        exit =
            shrinkVertically(dockTween(held, scale), shrinkTowards = Alignment.Bottom) +
                fadeOut(dockTween(held, scale)),
    ) {
        Box(
            Modifier.layout { measurable, constraints ->
                val part = measurable.measure(constraints)
                if (counted && transition.currentState != open) {
                    pull?.grows(slot, if (open) part.height else -part.height)
                }
                layout(part.width, part.height) { part.place(0, 0) }
            },
        ) { content() }
    }
}
