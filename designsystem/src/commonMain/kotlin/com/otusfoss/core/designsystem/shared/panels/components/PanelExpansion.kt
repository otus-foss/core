package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.tokens.layout.QuickViewTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * How far a [ContextPanel] has grown below its header row, which the user drags: the panel follows
 * the finger, then settles on the nearest of its [stops] when the finger lifts, or on the next one
 * the way a fling went. Stop 0 is the panel as it always is. Code opens a stop with [expandTo].
 */
@Stable
public class PanelExpansion internal constructor(
    private val scope: CoroutineScope,
    private val skips: Boolean,
    startsAt: Int = 0,
) {
    internal var stops: List<Float> = listOf(0f)

    /** Holds the grown room's content, so a keyboard can be sent into it. */
    internal val room = FocusRequester()
    private var motionScale = 1f
    private var flingSpeed = 0f
    private var running: Job? = null

    /** Whether the user is dragging the panel right now. */
    public var dragging: Boolean by mutableStateOf(false)
        private set

    /** Whether the running animation heads up to its stop, from below it. */
    private var rising = false

    /** Whether the panel was opened straight to its stop, past the ones in between. */
    private var direct = false

    /** The last stop past the start, which a panel opened straight to it goes back to while it closes. */
    private var openedStop = 0
    private var content: Any? = null

    /** The extra height in pixels, between 0 and the last stop. */
    internal var height by mutableFloatStateOf(0f)
        private set

    /**
     * Whether the stops in between are passed by, so what shows at them should stay hidden: while
     * the panel moves past a stop without stopping, and for as long as it was opened straight to a
     * stop, such as by a button that opens every filter, until it is back at the start.
     */
    public var skipping: Boolean by mutableStateOf(false)
        private set

    /**
     * Whether the user drags the panel or it animates to a stop, rather than resting, so a change
     * of position comes from the panel itself and not from the layout, such as the keyboard.
     */
    public var moving: Boolean by mutableStateOf(false)
        private set

    /** The stop the panel last settled on or is heading to. */
    public var stop: Int by mutableIntStateOf(startsAt)
        private set
    private var placed = false

    /**
     * Where the panel is between its stops: 0 at the first, 1 at the second, 1.5 halfway to the
     * third. Content that shows at a stop fades with it.
     */
    public val position: Float
        get() {
            if (stops.size < 2) return 0f
            // Stops within a pixel are one height, such as a full search room and every filter; at
            // such a height the panel is at the one of them it heads for.
            var next = stops.indexOfFirst { it >= height - TIE }.coerceAtLeast(1)
            if (stop > next && stops[stop] - stops[next] < TIE) next = stop
            val start = stops[next - 1]
            val span = (stops[next] - start).takeIf { it >= TIE } ?: return next.toFloat()
            return (next - 1) + ((height - start) / span).coerceIn(0f, 1f)
        }

    /** Whether the panel only follows its stop to a new height, rather than move between stops. */
    private var resizing by mutableStateOf(false)

    /** What [heldPosition] still stands off [position] after a drag took over a resize. */
    private val lag = EasedGap(scope)

    /**
     * [position], but the stop itself while the panel only follows it to a new height, such as a
     * month with another number of weeks. What a resting room draws then holds still.
     */
    internal val heldPosition: Float
        get() = if (resizing) stop.toFloat() else (position + lag.left).coerceIn(0f, stops.lastIndex.toFloat())

    /**
     * Whether the panel stands out past its first stop, so what is behind it should not take taps.
     * Derived, so a screen that reads it recomposes when it flips, not on every frame of a drag.
     */
    public val expanded: Boolean by derivedStateOf { height > 0f }

    /** Moves to [target] on the app's motion curve, such as when a button opens the full panel. */
    public fun expandTo(target: Int) {
        moveTo(target, Motion.tween(scale = motionScale))
    }

    private fun moveTo(
        target: Int,
        spec: AnimationSpec<Float>,
    ) {
        val index = target.coerceIn(0, stops.lastIndex)
        val jumps = skips && abs(index - position) > 1f
        if (jumps && index > 0) direct = true
        skipping = jumps || direct
        stop = index
        if (index > 0) openedStop = index
        dragging = false
        resizing = false
        running?.cancel()
        val from = height
        rising = stops[index] >= from
        // The target is read on every frame, so a stop that moves meanwhile, such as with the
        // keyboard, is followed rather than overshot, and the panel only ever moves toward it.
        moving = true
        running =
            scope.launch {
                animate(0f, 1f, animationSpec = spec) { fraction, _ ->
                    val target = stops[index]
                    val next = lerp(from, target, fraction)
                    height =
                        if (rising) {
                            next.coerceIn(minOf(height, target), target)
                        } else {
                            next.coerceIn(target, maxOf(height, target))
                        }
                }
                // A stop can move in the last frame, such as when its content is measured late.
                if (abs(stops[index] - height) >= TIE) return@launch moveTo(index, spec)
                if (index == 0) direct = false
                skipping = direct
                moving = false
                resizing = false
            }
    }

    /**
     * Takes the panel to [held], the height its stop has now. A moving panel already heads there. A
     * resting one moves on the motion curve for new content, and else follows at once, as with the
     * keyboard, rather than stand off its stop and read as dragged. New content during such a move
     * starts it again from here.
     */
    private fun follow(
        held: Float,
        changed: Boolean,
    ) {
        if (dragging) return
        val resting = running?.isActive != true
        when {
            changed && (resting || resizing) -> {
                moveTo(stop, Motion.tween(scale = motionScale))
                resizing = true
            }

            resting -> {
                height = held
            }
        }
    }

    /** A drag that ended right on a stop: nothing left to animate, but the panel is at that stop. */
    private fun settled() {
        dragging = false
        if (abs(stops[stop] - height) >= TIE) stop = stops.indexOfFirst { abs(it - height) < TIE }.coerceAtLeast(0)
        if (height == 0f) direct = false
        skipping = direct
        if (running?.isActive != true) moving = false
    }

    /** Ends a drag: settles from between stops, or stays on the stop it ended on. */
    internal fun endDrag(velocity: Float) = if (height !in stops) release(velocity) else settled()

    /** Back to the panel as it always is. */
    public fun collapse(): Unit = expandTo(0)

    internal fun drag(delta: Float) {
        // What is drawn stood on the stop, so it eases to where the panel really is rather than jump.
        if (resizing) lag.close(stop - position, Motion.tween(scale = motionScale))
        dragging = true
        moving = true
        resizing = false
        skipping = direct
        running?.cancel()
        height = (height + delta).coerceIn(0f, stops.last())
    }

    internal fun release(velocity: Float) {
        // Opened straight to a stop, the panel only goes back to it or to the start.
        val choices = if (direct) listOf(0, if (stop > 0) stop else openedStop) else stops.indices.toList()
        val target =
            when {
                velocity > flingSpeed -> choices.firstOrNull { stops[it] > height } ?: choices.last()
                velocity < -flingSpeed -> choices.lastOrNull { stops[it] < height } ?: 0
                else -> choices.minBy { abs(stops[it] - height) }
            }
        // The panel is already moving, so it carries on at once, decelerating, for only as long as
        // the distance left needs.
        val span = (stops.zipWithNext { a, b -> b - a }.maxOrNull() ?: 1f).coerceAtLeast(1f)
        val left = (abs(stops[target] - height) / span).coerceIn(SHORTEST_SETTLE, 1f)
        val millis = Motion.millis(MotionSpeed.Normal, motionScale) * left
        moveTo(target, TweenSpec(millis.roundToInt(), easing = MotionCurve.Enter.easing))
    }

    internal val connection: NestedScrollConnection = scrollConnection()

    internal fun configure(
        stops: List<Float>,
        motionScale: Float,
        flingSpeed: Float,
        content: Any?,
    ) {
        val before = this.stops.getOrNull(stop)
        val changed = content != this.content
        this.content = content
        // As many stops as asked for, also when one has no room, such as on a short window, so a stop
        // index stays valid.
        this.stops = listOf(0f) + stops.map { it.coerceAtLeast(TIE) }.sorted()
        if (stop > this.stops.lastIndex) stop = this.stops.lastIndex
        this.motionScale = motionScale
        this.flingSpeed = flingSpeed
        val held = this.stops.getOrNull(stop) ?: 0f
        when {
            !placed -> height = held
            held != (before ?: held) -> follow(held, changed)
        }
        placed = true
        // The animation reaches a moved stop only on its next frame; a panel rising to a stop that
        // shrank stops at it now, so it never reads as past it meanwhile.
        if (running?.isActive == true && rising && height > held) height = held
        if (height > this.stops.last()) height = this.stops.last()
    }
}

/**
 * A [PanelExpansion] whose stops, after the panel as it always is, are [stops] of extra height in
 * order, such as a quick view and then every filter. It settles on the app's motion curve at the
 * user's animation speed. When a stop moves under a resting panel it follows at once, as with the
 * keyboard, unless the [content] it grows for changed too, such as a search getting its first
 * letter; then it moves on the motion curve.
 *
 * With [skips], opening straight to a stop passes the ones between by, as a button that opens every
 * filter does. Turn it off where a drag should always reach every stop, such as a week, a month, and
 * a year. The panel stands at [startsAt] from its first frame, such as a search room a screen comes back to.
 */
@Composable
public fun rememberPanelExpansion(
    stops: List<Dp>,
    content: Any? = null,
    skips: Boolean = true,
    startsAt: Int = 0,
): PanelExpansion {
    val scope = rememberCoroutineScope()
    val expansion = remember(scope, skips) { PanelExpansion(scope, skips, startsAt) }
    val density = LocalDensity.current
    val motionScale = LocalMotionScale.current
    // Unobserved, so the panel's height changing on every frame does not recompose the caller.
    Snapshot.withoutReadObservation {
        with(density) {
            expansion.configure(stops.map { it.toPx() }, motionScale, QuickViewTokens.flingSpeed.toPx(), content)
        }
    }
    return expansion
}

/** The shortest settle, as a share of a full one, so a release next to a stop still eases in. */
private const val SHORTEST_SETTLE = 0.35f

/** Pixels within which two stops count as one height. */
private const val TIE = 1f
