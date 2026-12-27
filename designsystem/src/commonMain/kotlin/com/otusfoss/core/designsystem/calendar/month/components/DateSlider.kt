package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.shared.swipe.components.slide
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Shows [page] and turns it with a sideways swipe, which [onTurn] takes. A page the caller changes
 * to from elsewhere slides in from its side, however far it is. Only the pages on screen are
 * composed. The swipe stays here, so it never opens the sidebar.
 */
@Composable
internal fun <T> DateSlider(
    page: T,
    turns: DateTurns<T>,
    onTurn: (T) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T, List<CustomAccessibilityAction>) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val slider = remember(scope) { Slider(scope, page) }
    val density = LocalDensity.current
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    slider.fling = with(density) { DateRoomTokens.pageFling.toPx() }
    slider.motionScale = LocalMotionScale.current
    LaunchedEffect(page) { slider.follow(page, turns.order) }
    // The same place in the order shows the newest page at once, such as with another day selected.
    val shown = if (turns.order(page) == turns.order(slider.shown)) page else slider.shown
    val turn = { direction: Int -> slider.turn(shown, direction, turns.step)?.let(onTurn) != null }
    val actions =
        listOf(-1 to "Previous", 1 to "Next")
            .filter { (side, _) -> turns.step(shown, side) != null }
            .map { (side, name) -> CustomAccessibilityAction("$name ${turns.unit}") { turn(side) } }
    val drag = remember { DragEnd() }
    Box(
        modifier
            .clipToBounds()
            .onSizeChanged { slider.width = it.width.toFloat() }
            .draggable(
                rememberDraggableState { slider.drag(it * sign, shown, turns.step) },
                Orientation.Horizontal,
                interactionSource = drag,
                onDragStopped = { velocity ->
                    slider.release(velocity * sign, shown, drag.cancelled)?.let(onTurn)
                },
            ),
    ) {
        // Keyed by place in the order, so the page turned to keeps what it composed while coming in.
        listOfNotNull(slider.other?.let { it to slider.otherSide }, shown to 0).forEach { (shownPage, side) ->
            key(turns.order(shownPage)) {
                val hidden = if (side == 0) Modifier else Modifier.clearAndSetSemantics {}
                Box(
                    hidden.graphicsLayer { translationX = (slider.offset + side * slider.width) * sign },
                ) { content(shownPage, if (side == 0) actions else emptyList()) }
            }
        }
    }
}

/**
 * Keeps whether the last drag was cancelled, which `draggable` says here before it stops the drag
 * with no velocity, as it does a finger lifted at rest.
 */
private class DragEnd(
    private val source: MutableInteractionSource = MutableInteractionSource(),
) : MutableInteractionSource by source {
    var cancelled = false
        private set

    override suspend fun emit(interaction: Interaction) {
        cancelled = interaction is DragInteraction.Cancel
        source.emit(interaction)
    }
}

/**
 * The page on screen and, while it turns, the [other] one beside it. Offsets run toward the next
 * page, whatever the layout direction: a negative one shows the page after.
 */
@Stable
private class Slider<T>(
    private val scope: CoroutineScope,
    first: T,
) {
    var shown by mutableStateOf(first)
        private set
    var other by mutableStateOf<T?>(null)
        private set

    /** Where the other page sits: -1 before the shown one, 1 after it. */
    var otherSide by mutableIntStateOf(1)
        private set
    var offset by mutableFloatStateOf(0f)
        private set
    var width = 1f
    var fling = 0f
    var motionScale = 1f
    private var running: Job? = null

    fun drag(
        delta: Float,
        current: T,
        step: (T, Int) -> T?,
    ) {
        // A turn cut short may hold a page far from this one beside it, so its neighbor takes over.
        val interrupted = running?.isActive == true
        running?.cancel()
        shown = current
        offset = (offset + delta).coerceIn(-width, width)
        val side = if (offset < 0f) 1 else -1
        if (interrupted || other == null || otherSide != side) {
            otherSide = side
            other = step(current, side)
        }
        // There is no page on this side to uncover, so this one holds still.
        if (other == null) offset = 0f
    }

    /**
     * Turns to the other page when the swipe went far or fast enough, and gives it; else returns. A
     * [cancelled] swipe always returns.
     */
    fun release(
        velocity: Float,
        current: T,
        cancelled: Boolean,
    ): T? {
        val next = other ?: return null
        val turned = !cancelled && pageTurn(-offset, -velocity, width, fling) == otherSide
        if (turned) swap(current, next, otherSide)
        settle()
        return next.takeIf { turned }
    }

    /** Turns one page in [direction] on request, such as from a screen reader, and gives it if there is one. */
    fun turn(
        current: T,
        direction: Int,
        step: (T, Int) -> T?,
    ): T? {
        val next = step(current, direction) ?: return null
        running?.cancel()
        offset = 0f
        swap(current, next, direction)
        settle()
        return next
    }

    /** Slides to [page] when the caller shows another one than this turned to. */
    fun follow(
        page: T,
        order: (T) -> Int,
    ) {
        val direction = order(page).compareTo(order(shown))
        if (direction == 0) {
            shown = page
            return
        }
        running?.cancel()
        offset = 0f
        swap(shown, page, direction.coerceIn(-1, 1))
        settle()
    }

    /** Makes [next], on [side] of [current], the shown page, without moving either on screen. */
    private fun swap(
        current: T,
        next: T,
        side: Int,
    ) {
        shown = next
        other = current
        offset += side * width
        otherSide = -side
    }

    private fun settle() {
        running?.cancel()
        running =
            scope.launch {
                slide(offset, 0f, MotionCurve.Enter, motionScale) { offset = it }
                other = null
            }
    }
}
