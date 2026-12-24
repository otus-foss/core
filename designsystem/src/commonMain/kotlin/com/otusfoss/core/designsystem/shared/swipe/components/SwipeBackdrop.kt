package com.otusfoss.core.designsystem.shared.swipe.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.OnAccent
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.rows.SwipeTokens

/**
 * The accent band behind a swiped row, edge to edge at the row's height, which the row slides off.
 * Its icon sits [edgeInset] in from the band's edge, where the row's content begins. Once [armed],
 * so when a release would act, the icon grows and the action's word opens beside it. A release
 * that commits brightens the band by [flash].
 */
@Composable
internal fun SwipeBackdrop(
    action: SwipeAction,
    armed: Boolean,
    fromStart: Boolean,
    flash: Float,
    edgeInset: PaddingValues,
    modifier: Modifier,
) {
    val left = fromStart == (LocalLayoutDirection.current == LayoutDirection.Ltr)
    val growth by animateFloatAsState(if (armed) 1f else 0f, motionTween(MotionSpeed.Quick), label = "Swipe icon")
    Box(
        modifier
            .background(OtusColors.accentDark)
            .drawBehind { if (flash > 0f) drawRect(OtusColors.text1.copy(alpha = flash)) },
    ) {
        Row(
            Modifier
                .align(if (fromStart) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(edgeInset)
                .padding(horizontal = lerp(SwipeTokens.iconInset, SwipeTokens.inset, growth)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SwipeWord(action.action.label, armed, if (fromStart) Alignment.Start else Alignment.End)
            Box(
                Modifier.graphicsLayer {
                    scaleX = lerp(SwipeTokens.ICON_START_SCALE, 1f, growth)
                    scaleY = scaleX
                    transformOrigin = TransformOrigin(if (left) 0f else 1f, CENTER)
                },
            ) { OnAccent { Symbol(action.symbol) } }
        }
    }
}

/** What a release will do, which opens from its [edge] side while [shown]. */
@Composable
private fun RowScope.SwipeWord(
    label: String,
    shown: Boolean,
    edge: Alignment.Horizontal,
) = AnimatedVisibility(
    shown,
    enter = expandHorizontally(motionTween(MotionSpeed.Quick), edge) + fadeIn(motionTween(MotionSpeed.Quick)),
    exit = shrinkHorizontally(motionTween(MotionSpeed.Quick), edge) + fadeOut(motionTween(MotionSpeed.Quick)),
) {
    Text(
        label,
        Modifier.padding(end = SwipeTokens.gap),
        color = OtusColors.onAccent,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        softWrap = false,
    )
}

private const val CENTER = 0.5f

/**
 * Settles a release by distance alone. Past [threshold], [commit] takes over the row and moves it
 * from where it was released; anything shorter, or a side [commit] declines, returns to rest at a
 * pace set by [motionScale].
 */
internal fun thresholdFlingBehavior(
    state: AnchoredDraggableState<SwipeAnchor>,
    threshold: Float,
    motionScale: Float,
    commit: (SwipeAnchor) -> Boolean,
): TargetedFlingBehavior =
    object : TargetedFlingBehavior {
        override suspend fun ScrollScope.performFling(
            initialVelocity: Float,
            onRemainingDistanceUpdated: (Float) -> Unit,
        ): Float {
            val start = state.requireOffset()
            val target = swipeTarget(start, threshold, state.anchors)
            if (target != SwipeAnchor.Settled && commit(target)) return 0f
            val end = state.anchors.positionOf(SwipeAnchor.Settled)
            var previous = start
            onRemainingDistanceUpdated(end - start)
            animate(start, end, animationSpec = Motion.tween(MotionSpeed.Relaxed, scale = motionScale)) { value, _ ->
                previous += scrollBy(value - previous)
                onRemainingDistanceUpdated(end - previous)
            }
            return 0f
        }
    }

internal enum class SwipeAnchor { EndToStart, Settled, StartToEnd }

internal fun SwipeAnchor?.pick(
    startToEnd: SwipeAction?,
    endToStart: SwipeAction?,
): SwipeAction? =
    when (this) {
        SwipeAnchor.StartToEnd -> startToEnd
        SwipeAnchor.EndToStart -> endToStart
        SwipeAnchor.Settled, null -> null
    }

/** The side a row at [offset] is revealing, measured toward the end edge. */
internal fun directionOf(offset: Float): SwipeAnchor =
    when {
        offset > 0f -> SwipeAnchor.StartToEnd
        offset < 0f -> SwipeAnchor.EndToStart
        else -> SwipeAnchor.Settled
    }

/** Where a release at [offset] settles: a side only when it is past [threshold] and has an action. */
internal fun swipeTarget(
    offset: Float,
    threshold: Float,
    anchors: DraggableAnchors<SwipeAnchor>,
): SwipeAnchor =
    when {
        offset >= threshold && anchors.hasPositionFor(SwipeAnchor.StartToEnd) -> SwipeAnchor.StartToEnd
        offset <= -threshold && anchors.hasPositionFor(SwipeAnchor.EndToStart) -> SwipeAnchor.EndToStart
        else -> SwipeAnchor.Settled
    }
