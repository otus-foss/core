package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import org.jetbrains.compose.resources.DrawableResource

/** What a bar's primary shows: its symbol and label. */
internal data class PrimaryFace(
    val symbol: DrawableResource,
    val label: String,
)

/**
 * What the frontmost bar shows: its primary's [face], which swaps as it changes. [inFront] says
 * whether this bar is the frontmost hosted bar itself.
 */
internal class FrontBar(
    val face: Transition<PrimaryFace>,
    val inFront: Boolean,
)

/**
 * The frontmost bar's primary face, which is [primary]'s while this bar is in front. A new bar
 * starts from what is in front, so it changes from the bar it covers or replaces. That happens
 * when a page opens over another, closes back to the one beneath, a selection's bar replaces a
 * list's, or a primary changes in place. Only bars in an [ActionBarHost] take part; any other
 * bar, such as a settings preview, shows its own.
 */
@Composable
internal fun rememberFrontBar(primary: BarAction): FrontBar {
    val symbol = requireNotNull(primary.symbol) { "A primary action needs a symbol" }
    val own = PrimaryFace(symbol, primary.action.label)
    val host = LocalBarHost.current
    val hosted = host != null
    val slot = remember { FrontBars.Slot(own) }
    // This bar's own face while it is in front, since its slot catches up only after composing.
    val front = FrontBars.slots.lastOrNull().takeIf { hosted && it !== slot }
    val face = front?.face ?: own
    val state = remember { MutableTransitionState(face) }
    SideEffect { slot.face = own }
    DisposableEffect(slot, host) {
        if (host != null) FrontBars.add(slot, host)
        onDispose { FrontBars.slots -= slot }
    }
    state.targetState = face
    return FrontBar(
        rememberTransition(state, label = "Primary face"),
        inFront = hosted && FrontBars.slots.lastOrNull() === slot,
    )
}

/** The [ActionBarHost] a bar sits in, by its number, so it takes part in [FrontBars]; null outside one. */
internal val LocalBarHost = staticCompositionLocalOf<Int?> { null }

/** A new [ActionBarHost]'s number, higher than that of every page it opens over. */
@Composable
internal fun rememberBarHost(): Int = remember { FrontBars.nextHost() }

/**
 * Draws [content] for the current face. When the symbol changes, the old content fades and scales
 * out on the exit curve while the new one fades and scales in on the enter curve, both quick.
 */
@Composable
internal fun Transition<PrimaryFace>.Swapping(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable (PrimaryFace) -> Unit,
) {
    val arrive = motionTween<Float>(MotionSpeed.Quick, MotionCurve.Enter)
    val leave = motionTween<Float>(MotionSpeed.Quick, MotionCurve.Exit)
    AnimatedContent(
        modifier,
        // No size transform: the content follows its container at once, such as a label in a widening bar.
        transitionSpec = {
            (fadeIn(arrive) + scaleIn(arrive)) togetherWith (fadeOut(leave) + scaleOut(leave)) using null
        },
        contentAlignment = contentAlignment,
        // A new label on the same symbol, such as a count, is the same action and changes in place.
        contentKey = { it.symbol },
    ) { content(it) }
}

/**
 * Every bar on screen, a page's before those of the pages over it and in the order they appeared
 * within it; the last one is in front. It is app-wide because each page has its own
 * [ActionBarHost], and a page can open over another.
 */
private object FrontBars {
    val slots = mutableStateListOf<Slot>()
    private var hosts = 0

    fun nextHost(): Int = hosts++

    /** Adds [slot] in front of its [host]'s bars, but behind those of a page that covers it. */
    fun add(
        slot: Slot,
        host: Int,
    ) {
        slot.host = host
        slots.add(slots.indexOfLast { it.host <= host } + 1, slot)
    }

    class Slot(
        face: PrimaryFace,
    ) {
        var face by mutableStateOf(face)
        var host = 0
    }
}
