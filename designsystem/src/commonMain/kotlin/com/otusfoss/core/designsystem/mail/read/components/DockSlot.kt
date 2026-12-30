package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed

/**
 * A place on a [MailDock] for a [value], or for nothing. Where a value with another [key] takes the place
 * of the last one, the last one fades out before the new one fades in, while the place's top edge follows,
 * so what is under it holds still. A value with the same key changes in place and sizes itself. While a
 * finger pulls the card, the change stands at the finger's share.
 */
@Composable
public fun <T : Any> DockSlot(
    value: T?,
    key: (T) -> Any,
    content: @Composable (T) -> Unit,
) {
    val motionScale = LocalMotionScale.current
    val pull = LocalDockPull.current
    val slot = remember { Any() }
    val current = value?.let(key)
    // What leaves is drawn from the last value its key had.
    val last = remember { mutableMapOf<Any, T>() }
    if (value != null && current != null) last[current] = value
    val heights = remember { mutableMapOf<Any?, Int>() }
    val transition = rememberDockTransition(current, "Dock slot")
    transition.AnimatedContent(
        transitionSpec = {
            val held = pull?.held != null
            val same = initialState == targetState
            val unfolds = initialState == null || targetState == null
            val fades = if (unfolds) unfold(held, motionScale) else swap(held, motionScale)
            fades using SizeTransform { _, _ -> if (same) snap() else dockTween(held, motionScale) }
        },
        contentAlignment = Alignment.BottomCenter,
        contentKey = { it },
    ) { shown ->
        val swapping = transition.currentState != current
        Box(
            Modifier.fillMaxWidth().layout { measurable, constraints ->
                val place = measurable.measure(constraints)
                val holding = pull?.takeIf { it.held != null }
                // What leaves keeps the height it had when the finger took hold.
                if (holding == null || shown == current || shown !in heights) heights[shown] = place.height
                if (swapping) holding?.let { heights.report(it, slot, transition.currentState, current) }
                layout(place.width, place.height) { place.place(0, 0) }
            },
        ) {
            val drawn = if (shown == current) value else shown?.let(last::get)
            if (drawn != null) CompositionLocalProvider(LocalDockSwapping provides swapping) { content(drawn) }
        }
    }
}

/** Tells [pull] how much [slot] grows once [next] takes the place of [before], where both were measured. */
private fun Map<Any?, Int>.report(
    pull: DockPull,
    slot: Any,
    before: Any?,
    next: Any?,
) {
    val from = this[before] ?: return
    val to = this[next] ?: return
    pull.grows(slot, to - from)
}

/** Something fades in as the place opens for it, or out as the place closes. */
private fun unfold(
    held: Boolean,
    motionScale: Float,
): ContentTransform =
    fadeIn(dockTween(held, motionScale, curve = MotionCurve.Enter)) togetherWith
        fadeOut(dockTween(held, motionScale, curve = MotionCurve.Exit))

/** One list fades out before the next one fades in, since two on top of each other cannot be read. */
private fun swap(
    held: Boolean,
    motionScale: Float,
): ContentTransform {
    // Under a finger both halves are as long, so the two together end with the place's edge.
    val incoming = if (held) MotionSpeed.Quick else MotionSpeed.Fast
    return fadeIn(dockTween(held, motionScale, incoming, MotionCurve.Enter, after = MotionSpeed.Quick)) togetherWith
        fadeOut(dockTween(held, motionScale, MotionSpeed.Quick, MotionCurve.Exit))
}
