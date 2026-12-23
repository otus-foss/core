package com.otusfoss.core.designsystem.shared.swipe.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.AnchoredDragScope
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.tokens.rows.SwipeTokens
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Hosts a row that reveals [startToEnd] when dragged toward the end edge and [endToStart] when
 * dragged toward the start edge. An accent band the row's height waits behind it, so the row slides
 * off it; give [content] an opaque background, such as a card. The band fills the whole width, so
 * with [edgeInset] between the row and the screen edges it reaches the edges while the row stays
 * inset. The
 * action's icon grows in beside its label until the fixed threshold, where a haptic marks that
 * release will act.
 * Releasing past it flashes and runs the action once; shorter drags spring back. The row stops
 * once its action is fully revealed, and drags cannot move it again until it is still. A null
 * action leaves that direction still, and a horizontal drag never reaches the row as a tap.
 * A dismissing action leaves the row at its revealed width for the list to remove. A row that
 * stays returns to rest when [settledBy], such as the row's own data, changes, or after
 * [SwipeTokens.DISMISS_RESTORE_MILLIS] when nothing changes, such as an action that opens a sheet
 * the user cancels. It returns even when its action took itself away, such as Archive on filed
 * mail. Rows given one [group] slide together; see [SwipeGroup]. Accessibility services offer both
 * actions as custom actions.
 */
@Composable
public fun SwipeActions(
    startToEnd: SwipeAction?,
    endToStart: SwipeAction?,
    modifier: Modifier = Modifier,
    edgeInset: PaddingValues = PaddingValues(),
    settledBy: Any? = null,
    group: SwipeGroup? = null,
    content: @Composable () -> Unit,
) {
    val threshold = with(LocalDensity.current) { SwipeTokens.threshold.toPx() }
    val motionScale = LocalMotionScale.current
    var width by remember { mutableIntStateOf(0) }
    // The swipe a release ran, until the row is back at rest. Meanwhile no release runs another one.
    var running by remember { mutableStateOf<RunningSwipe?>(null) }
    val state =
        rememberSwipeState(
            width,
            startToEnd = startToEnd != null || running?.side == SwipeAnchor.StartToEnd,
            endToStart = endToStart != null || running?.side == SwipeAnchor.EndToStart,
        )
    val flash = remember { Animatable(0f) }
    val fling =
        rememberSwipeRelease(state, threshold, flash, startToEnd, endToStart, { running }) { running = it }
    LaunchedEffect(settledBy) {
        snapshotFlow { running?.ran != false }.first { it }
        if (state.requireOffset() != 0f) state.returnToRest(motionScale)
    }
    val revealWidths = remember { mutableStateMapOf<SwipeAnchor, Float>() }
    val currentStartToEnd by rememberUpdatedState(startToEnd)
    val currentEndToStart by rememberUpdatedState(endToStart)
    val own =
        remember(state, flash, threshold) {
            {
                val offset = state.requireOffset()
                val dragSide = directionOf(offset)
                val side = running?.side ?: dragSide
                val action = running?.action ?: side.pick(currentStartToEnd, currentEndToStart)
                val rowOffset = boundedRevealOffset(offset, revealWidths[dragSide] ?: threshold)
                SwipeView(offset, rowOffset, action, side, flash.value)
            }
        }
    val offset = state.requireOffset()
    ThresholdHaptic(armed = abs(offset) >= threshold && directionOf(offset).pick(startToEnd, endToStart) != null)
    val view = group.view(own)
    Box(
        modifier
            .onSizeChanged { width = it.width }
            // Always claims horizontal drags, so a swipe toward a side without an action is not a tap.
            .anchoredDraggable(state, Orientation.Horizontal, flingBehavior = fling)
            .swipeAccessibility(startToEnd, endToStart),
    ) {
        val action = view.action
        if (action != null) {
            SwipeBackdrop(
                action,
                abs(view.offset),
                view.side == SwipeAnchor.StartToEnd,
                view.flash,
                edgeInset,
                Modifier.matchParentSize(),
            ) {
                revealWidths[view.side] = maxOf(threshold, it)
            }
        }
        SwipeForeground(view.rowOffset, edgeInset, content)
    }
}

/**
 * What releasing a drag past the threshold does: runs the side's action once, while none is
 * [running], so a row waiting at its anchor after a dismissing action only goes back.
 */
@Composable
private fun rememberSwipeRelease(
    state: AnchoredDraggableState<SwipeAnchor>,
    threshold: Float,
    flash: Animatable<Float, *>,
    startToEnd: SwipeAction?,
    endToStart: SwipeAction?,
    running: () -> RunningSwipe?,
    onRunning: (RunningSwipe?) -> Unit,
): TargetedFlingBehavior {
    val motionScale = LocalMotionScale.current
    val scope = rememberCoroutineScope()
    val currentStartToEnd by rememberUpdatedState(startToEnd)
    val currentEndToStart by rememberUpdatedState(endToStart)
    return remember(state, threshold, motionScale) {
        thresholdFlingBehavior(state, threshold, motionScale) { side ->
            val action =
                side
                    .pick(currentStartToEnd, currentEndToStart)
                    ?.takeIf { running() == null }
                    ?: return@thresholdFlingBehavior false
            // Set before the launch, so a second release in the same frame cannot also commit.
            val swipe = RunningSwipe(side, action)
            onRunning(swipe)
            scope
                .launch {
                    runSwipe(state, side, action, flash, motionScale)
                    swipe.ran = true
                    if (action.dismisses) state.returnUnlessRemoved(motionScale)
                }.invokeOnCompletion { onRunning(null) }
            true
        }
    }
}

/** The drag state, with anchors at the row's full width on each side that has an action. */
@Composable
private fun rememberSwipeState(
    width: Int,
    startToEnd: Boolean,
    endToStart: Boolean,
): AnchoredDraggableState<SwipeAnchor> {
    val state =
        remember {
            AnchoredDraggableState(SwipeAnchor.Settled, DraggableAnchors { SwipeAnchor.Settled at 0f })
        }
    val anchors =
        remember(width, startToEnd, endToStart) {
            DraggableAnchors {
                if (width > 0 && endToStart) SwipeAnchor.EndToStart at -width.toFloat()
                SwipeAnchor.Settled at 0f
                if (width > 0 && startToEnd) SwipeAnchor.StartToEnd at width.toFloat()
            }
        }
    SideEffect {
        val target = state.settledValue.takeIf { anchors.hasPositionFor(it) } ?: SwipeAnchor.Settled
        state.updateAnchors(anchors, newTarget = target)
    }
    return state
}

/** The action a release past the threshold ran, and the side it was revealed on. */
private class RunningSwipe(
    val side: SwipeAnchor,
    val action: SwipeAction,
) {
    /** Whether its slides are done; the row may still wait at the anchor for its list to remove it. */
    var ran by mutableStateOf(false)
}

/**
 * Runs [action] after a release toward [side]. The row slides to that side's anchor while the
 * action flashes. A dismissing action runs after its flash and leaves the row at the anchor for its
 * list to remove, or for [returnToRest] once its state changes or [returnUnlessRemoved] times out.
 * Any other action runs at once and the row returns to rest. The slides outrank user drags, so a
 * touch cannot stop the row halfway and release it past the threshold a second time.
 */
internal suspend fun runSwipe(
    state: AnchoredDraggableState<SwipeAnchor>,
    side: SwipeAnchor,
    action: SwipeAction,
    flash: Animatable<Float, *>,
    motionScale: Float,
) = coroutineScope {
    launch {
        flash.snapTo(SwipeTokens.FLASH_ALPHA)
        if (!action.dismisses) action.action.onClick()
        flash.animateTo(0f, Motion.tween(scale = motionScale))
        // Running a dismissing action removes the row, so it waits until the flash has faded.
        if (action.dismisses) action.action.onClick()
    }
    state.anchoredDrag(MutatePriority.PreventUserInput) { anchors ->
        slideTo(state.requireOffset(), anchors.positionOf(side), motionScale)
        if (!action.dismisses) slideTo(state.requireOffset(), anchors.positionOf(SwipeAnchor.Settled), motionScale)
    }
}

/**
 * Returns a dismissed row to rest if it is still composed and away from rest after
 * [SwipeTokens.DISMISS_RESTORE_MILLIS]. A removed row leaves composition, which cancels the wait,
 * and one that returns earlier ends it.
 */
internal suspend fun AnchoredDraggableState<SwipeAnchor>.returnUnlessRemoved(motionScale: Float) {
    withTimeoutOrNull(SwipeTokens.DISMISS_RESTORE_MILLIS) { snapshotFlow { requireOffset() }.first { it == 0f } }
    if (requireOffset() != 0f) returnToRest(motionScale)
}

/** Slides a row left at a dismissing action's anchor back to rest, ahead of any drag. */
internal suspend fun AnchoredDraggableState<SwipeAnchor>.returnToRest(motionScale: Float) =
    anchoredDrag(MutatePriority.PreventUserInput) { anchors ->
        slideTo(requireOffset(), anchors.positionOf(SwipeAnchor.Settled), motionScale)
    }

private suspend fun AnchoredDragScope.slideTo(
    from: Float,
    to: Float,
    motionScale: Float,
) {
    if (to.isNaN()) return
    animate(from, to, animationSpec = Motion.tween(MotionSpeed.Relaxed, scale = motionScale)) { value, _ ->
        dragTo(value)
    }
}

/** A haptic each time a drag crosses the point where releasing will act. */
@Composable
internal fun ThresholdHaptic(armed: Boolean) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(armed) { if (armed) haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) }
}

/** The row itself, [inset] from the edges and moved by [offset]; opaque so the revealed area never shows through it. */
@Composable
private fun SwipeForeground(
    offset: Float,
    inset: PaddingValues,
    content: @Composable () -> Unit,
) {
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    Box(
        Modifier
            .fillMaxWidth()
            .padding(inset)
            .offset { IntOffset((offset * sign).roundToInt(), 0) },
    ) { content() }
}

/** Offers the row's swipes as custom actions, so they work without the gesture. */
private fun Modifier.swipeAccessibility(vararg actions: SwipeAction?): Modifier =
    semantics {
        customActions =
            actions.filterNotNull().map { action ->
                CustomAccessibilityAction(action.action.label) {
                    action.action.onClick()
                    true
                }
            }
    }
