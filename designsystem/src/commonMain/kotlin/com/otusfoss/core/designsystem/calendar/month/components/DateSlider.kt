package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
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
import com.otusfoss.core.designsystem.shared.swipe.components.DismissRule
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
    val turn = { direction: Int -> onTurn(slider.turn(shown, direction, turns.step)) }
    val actions =
        listOf(
            CustomAccessibilityAction("Previous ${turns.unit}") {
                turn(-1)
                true
            },
            CustomAccessibilityAction("Next ${turns.unit}") {
                turn(1)
                true
            },
        )
    Box(
        modifier
            .clipToBounds()
            .onSizeChanged { slider.width = it.width.toFloat() }
            .draggable(
                rememberDraggableState { slider.drag(it * sign, shown, turns.step) },
                Orientation.Horizontal,
                onDragStopped = { velocity -> slider.release(velocity * sign, shown)?.let(onTurn) },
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
        step: (T, Int) -> T,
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
    }

    /** Turns to the other page when the swipe went far or fast enough, and gives it; else returns. */
    fun release(
        velocity: Float,
        current: T,
    ): T? {
        val next = other ?: return null
        val rule = DismissRule(width * DateRoomTokens.PAGE_FRACTION, fling)
        val turned = rule.dismisses(-offset * otherSide, -velocity * otherSide)
        if (turned) swap(current, next, otherSide)
        settle()
        return next.takeIf { turned }
    }

    /** Turns one page in [direction] on request, such as from a screen reader, and gives it. */
    fun turn(
        current: T,
        direction: Int,
        step: (T, Int) -> T,
    ): T {
        running?.cancel()
        offset = 0f
        val next = step(current, direction)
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
