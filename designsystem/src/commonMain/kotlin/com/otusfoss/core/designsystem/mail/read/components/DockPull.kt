package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import com.otusfoss.core.designsystem.shared.swipe.components.DismissRule
import com.otusfoss.core.designsystem.shared.swipe.components.slide
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min

/**
 * A finger pulling a part of a [MailDock] open, with an upward drag that began on [pullsOpen]. While a
 * part is [held], the caller draws the card as it will be with that part open, and the card's parts stand
 * at the finger's [share] of the way there, so the card's top edge keeps up with the finger. Nothing
 * opens before the finger lets go far enough up, or flicks up.
 */
@Stable
public class DockPull internal constructor(
    private val scope: CoroutineScope,
    private val open: (Any) -> Unit,
) {
    /** What the finger pulls, until it is open or back; null otherwise. */
    public var held: Any? by mutableStateOf(null)
        private set

    /** How far open the held part is, from 0 to 1. */
    public var share: Float by mutableFloatStateOf(0f)
        private set

    private var travel = 0f
    private val growth = mutableMapOf<Any, Int>()
    private var settling: Job? = null

    internal var openAfter = 0f
    internal var flick = 0f
    internal var motionScale = 1f

    /** Lets go of what is held without opening it, such as when the card turns to another page. */
    public fun drop() {
        settling?.cancel()
        settling = null
        held = null
        share = 0f
        travel = 0f
        growth.clear()
    }

    internal fun start(part: Any) {
        drop()
        held = part
    }

    /** The finger is [up] pixels above where the drag began. */
    internal fun drag(up: Float) {
        travel = up.coerceAtLeast(0f)
        follow()
    }

    /** The card grows by [pixels] in [slot] once the held part is open, or shrinks where negative. */
    internal fun grows(
        slot: Any,
        pixels: Int,
    ) {
        if (held == null || settling != null || growth[slot] == pixels) return
        growth[slot] = pixels
        follow()
    }

    /** Opens what is held if the finger, going up at [velocity], pulled far enough or flicked. */
    internal fun release(velocity: Float) {
        // A short part opens once half of it is out, so its whole height is never needed.
        val distance = if (reach > 0) min(openAfter, reach / 2f) else openAfter
        settle(velocity >= -flick && DismissRule(distance, flick).dismisses(travel, velocity))
    }

    internal fun cancel() = settle(opens = false)

    private val reach: Int get() = abs(growth.values.sum())

    private fun follow() {
        if (settling != null) return
        // 0 until the card has measured what it opens, so it never overshoots the finger.
        share = if (reach == 0) 0f else (travel / reach).coerceIn(0f, 1f)
    }

    private fun settle(opens: Boolean) {
        val part = held ?: return
        settling =
            scope.launch {
                // A part with nothing to grow, such as a sheet over the page, has no way to travel.
                if (reach > 0) {
                    val curve = if (opens) MotionCurve.Enter else MotionCurve.Exit
                    slide(share, if (opens) 1f else 0f, curve, motionScale) { share = it }
                }
                if (opens) open(part)
                settling = null
                drop()
            }
    }
}

/** A [DockPull] that runs [onOpen] with what was pulled open. */
@Composable
public fun rememberDockPull(onOpen: (Any) -> Unit): DockPull {
    val scope = rememberCoroutineScope()
    val open by rememberUpdatedState(onOpen)
    val pull = remember(scope) { DockPull(scope) { open(it) } }
    with(LocalDensity.current) {
        pull.openAfter = ReadTokens.pullToOpen.toPx()
        pull.flick = ReadTokens.pullFlick.toPx()
    }
    pull.motionScale = LocalMotionScale.current
    return pull
}

/** The pull of the [MailDock] around, or null outside one. */
internal val LocalDockPull = staticCompositionLocalOf<DockPull?> { null }
