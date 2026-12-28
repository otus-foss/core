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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.tokens.rows.SwipeTokens
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs

/**
 * Hosts a row that reveals [startToEnd] when dragged toward the end edge and [endToStart] when
 * dragged toward the start edge. An accent band the row's height waits behind it, so the row slides
 * off it. The row slides as one sheet of the page's color as wide as the band, with [content] inside
 * [edgeInset], so [content] needs no background of its own. The
 * action shows as an icon until the fixed threshold, where a haptic marks that release will act, the
 * icon grows, and the action's word opens beside it.
 * Releasing past it flashes and runs the action once; shorter drags spring back. The row follows
 * the finger, and drags cannot move it again until it is still. A null
 * action leaves that direction still, and a horizontal drag never reaches the row as a tap.
 * A dismissing action slides the row out for the list to remove, and runs also when the row is
 * scrolled away during that slide. A row that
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
    val release = remember { mutableStateOf<RunningSwipe?>(null) }
    val running by release
    val state =
        rememberSwipeState(
            width,
            startToEnd = startToEnd != null || running?.side == SwipeAnchor.StartToEnd,
            endToStart = endToStart != null || running?.side == SwipeAnchor.EndToStart,
        )
    val flash = remember { Animatable(0f) }
    val fling = rememberSwipeRelease(state, threshold, flash, startToEnd, endToStart, group, release)
    LaunchedEffect(settledBy) {
        snapshotFlow { running?.ran != false }.first { it }
        if (state.requireOffset() != 0f) state.returnToRest(motionScale)
    }
    val currentStartToEnd by rememberUpdatedState(startToEnd)
    val currentEndToStart by rememberUpdatedState(endToStart)
    val own =
        remember(state, flash, threshold) {
            {
                val offset = state.requireOffset()
                val side = running?.side ?: directionOf(offset)
                val action = running?.action ?: side.pick(currentStartToEnd, currentEndToStart)
                SwipeView(offset, action, side, armed = abs(offset) >= threshold, flash.value)
            }
        }
    val offset = state.requireOffset()
    ThresholdHaptic(armed = abs(offset) >= threshold && directionOf(offset).pick(startToEnd, endToStart) != null)
    val view = group.view(own)
    val offered = customActions(startToEnd, endToStart)
    Box(
        modifier
            .onSizeChanged { width = it.width }
            // Always claims horizontal drags, so a swipe toward a side without an action is not a tap.
            .anchoredDraggable(state, Orientation.Horizontal, flingBehavior = fling)
            .semantics { customActions = offered },
    ) {
        val action = view.action
        if (action != null) {
            SwipeBackdrop(
                action,
                view.armed,
                view.side == SwipeAnchor.StartToEnd,
                view.flash,
                edgeInset,
                Modifier.matchParentSize(),
            )
        }
        CompositionLocalProvider(LocalSwipeActions provides offered) {
            SwipeForeground(view.offset, edgeInset, content)
        }
    }
}

/**
 * What releasing a drag past the threshold does: runs the side's action once, while none is
 * [running] in the row or its [group], so a row waiting at its anchor after a dismissing action only
 * goes back.
 */
@Composable
private fun rememberSwipeRelease(
    state: AnchoredDraggableState<SwipeAnchor>,
    threshold: Float,
    flash: Animatable<Float, *>,
    startToEnd: SwipeAction?,
    endToStart: SwipeAction?,
    group: SwipeGroup?,
    running: MutableState<RunningSwipe?>,
): TargetedFlingBehavior {
    val motionScale = LocalMotionScale.current
    val scope = rememberCoroutineScope()
    val currentStartToEnd by rememberUpdatedState(startToEnd)
    val currentEndToStart by rememberUpdatedState(endToStart)
    val currentGroup by rememberUpdatedState(group)
    return remember(state, threshold, motionScale) {
        thresholdFlingBehavior(state, threshold, motionScale) { side ->
            val action =
                side
                    .pick(currentStartToEnd, currentEndToStart)
                    ?.takeIf { running.value == null && currentGroup?.released != true }
                    ?: return@thresholdFlingBehavior false
            // Set before the launch, so a second release in the same frame cannot also commit.
            val swipe = RunningSwipe(side, action)
            running.value = swipe
            val claimed = currentGroup?.also { it.released = true }
            scope
                .launch {
                    runSwipe(state, side, action, flash, motionScale)
                    swipe.ran = true
                    if (action.dismisses) state.returnUnlessRemoved(motionScale)
                }.invokeOnCompletion {
                    claimed?.released = false
                    running.value = null
                }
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
 * Runs [action] after a release toward [side], while the band flashes. A dismissing action slides
 * the row out first, so its list removes a row that is already gone. The row then waits there, for
 * [returnToRest] once its state changes or [returnUnlessRemoved] times out. Any other action runs at
 * once and the row returns to rest. The slides outrank user drags, so a touch cannot stop the row
 * halfway and release it past the threshold a second time. A dismissing action also runs when the
 * slide is cancelled, as by a list that drops the row once it has scrolled off.
 */
internal suspend fun runSwipe(
    state: AnchoredDraggableState<SwipeAnchor>,
    side: SwipeAnchor,
    action: SwipeAction,
    flash: Animatable<Float, *>,
    motionScale: Float,
) {
    if (!action.dismisses) action.action.onClick()
    try {
        coroutineScope {
            launch {
                flash.snapTo(SwipeTokens.FLASH_ALPHA)
                flash.animateTo(0f, Motion.tween(scale = motionScale))
            }
            state.anchoredDrag(MutatePriority.PreventUserInput) { anchors ->
                val end = if (action.dismisses) side else SwipeAnchor.Settled
                slideTo(state.requireOffset(), anchors.positionOf(end), motionScale)
            }
        }
    } finally {
        if (action.dismisses) action.action.onClick()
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

/** The row's swipes as custom actions, so they work without the gesture. */
private fun customActions(vararg actions: SwipeAction?): List<CustomAccessibilityAction> =
    actions.filterNotNull().map { action ->
        CustomAccessibilityAction(action.action.label) {
            action.action.onClick()
            true
        }
    }

/**
 * The swipes around a row, for a row with actions of its own to list beside them: a screen reader
 * takes the nearest list only.
 */
internal val LocalSwipeActions = compositionLocalOf<List<CustomAccessibilityAction>> { emptyList() }
