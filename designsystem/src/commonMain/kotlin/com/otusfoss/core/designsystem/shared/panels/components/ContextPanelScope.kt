package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.LocalControlVisualBounds
import com.otusfoss.core.designsystem.shared.controls.elements.drawEdgeFade
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens

/** Wrap each chip in [item] so its measured position drives its own cutout. */
public class ContextPanelScope internal constructor(
    private val geometry: PanelLayoutState,
    private val namespace: Any? = null,
    private val visibility: PillVisibility = PillVisibility({ 1f }, { true }),
) {
    @Composable
    public fun item(
        id: Any,
        content: @Composable () -> Unit,
    ) {
        val itemKey = if (namespace == null) id else namespace to id
        key(itemKey) {
            DisposableEffect(itemKey) { onDispose { geometry.removeItem(itemKey) } }
            CompositionLocalProvider(
                LocalControlVisualBounds provides { geometry.trackItem(itemKey, it, visibility) },
                content = content,
            )
        }
    }

    /**
     * Stretches a chip, such as a
     * [PickerChip][com.otusfoss.core.designsystem.shared.selection.components.PickerChip], across the rail's
     * visible width, inside the inset [PanelChipRail] keeps at both ends.
     */
    public fun Modifier.fillRail(): Modifier =
        layout { measurable, constraints ->
            val width = geometry.railWidth
            val fitted = if (width > 0) constraints.copy(minWidth = width, maxWidth = width) else constraints
            val placeable = measurable.measure(fitted)
            layout(placeable.width, placeable.height) { placeable.place(0, 0) }
        }

    /**
     * Chips in one row as wide as the rail, which does not scroll: a chip with a weight, such as a long
     * address, gives way to the buttons beside it. Each chip still needs its own [item].
     */
    @Composable
    public fun fittedRow(content: @Composable RowScope.() -> Unit) {
        Row(
            Modifier.fillRail(),
            horizontalArrangement = Arrangement.spacedBy(PanelTokens.railGap),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }

    /** Crossfade and resize pill groups around one rail anchor. Cutouts stay on their pills. */
    @Composable
    public fun transition(
        expanded: Boolean,
        content: @Composable ContextPanelScope.(Boolean) -> Unit,
    ) {
        val motionScale = LocalMotionScale.current
        AnimatedContent(
            targetState = expanded,
            contentAlignment = Alignment.CenterStart,
            transitionSpec = {
                // Moving an outgoing cutout above the rail creates a second contour that snaps back
                // to the incoming pill as the old one fades. Animate size and opacity at a stable Y.
                (EnterTransition.None togetherWith ExitTransition.None).using(
                    SizeTransform(clip = false) { _, _ -> Motion.tween(scale = motionScale) },
                )
            },
            label = "Panel pill group",
        ) { state ->
            // The pill layer's fade, also used by any cutout that must appear or leave under the surface.
            val fade =
                transition.animateFloat(
                    transitionSpec = { Motion.tween(scale = motionScale) },
                    label = "Panel pill visibility",
                ) { if (it == EnterExitState.Visible) 1f else 0f }
            val scope =
                remember(geometry, state, fade) {
                    ContextPanelScope(
                        geometry,
                        state,
                        PillVisibility({ fade.value }, { transition.targetState == EnterExitState.Visible }),
                    )
                }
            Row(
                Modifier.graphicsLayer { alpha = fade.value },
                horizontalArrangement = Arrangement.spacedBy(PanelTokens.railGap),
            ) { scope.content(state) }
        }
    }
}

@Composable
internal fun PanelChipRail(
    modifier: Modifier,
    geometry: PanelLayoutState,
    scroll: ScrollState,
    endInset: Dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .measuresRail(geometry, endInset)
            .onGloballyPositioned(geometry::trackViewport)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                // Fade by the pills' actual overflow. Scroll extent lags a resizing group, and an on/off
                // fade would snap when overflow begins or ends.
                val fade = Sizes.edgeFade.toPx().coerceAtMost(size.width / 2)
                val overflow = geometry.railOverflow()
                drawEdgeFade((overflow.left / fade).coerceIn(0f, 1f), fade, atEnd = false)
                drawEdgeFade((overflow.right / fade).coerceIn(0f, 1f), fade, atEnd = true)
            },
    ) {
        // Span the viewport so pills outside a resizing group are not clipped at its animated width.
        // Stretching only the rail would separate the pills from the panel's cutouts. The inset
        // scrolls with the pills, so a scrolled pill still reaches the screen edge.
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(scroll, overscrollEffect = null)
                .padding(start = PanelTokens.railInset, end = endInset),
            horizontalArrangement = Arrangement.spacedBy(PanelTokens.railGap),
        ) { content() }
    }
}

/**
 * Tells the chips how wide the rail is before they are measured. Reading the width from the finished
 * layout would give a chip that fills the rail one frame without it, in which pills wrap that fit.
 */
private fun Modifier.measuresRail(
    geometry: PanelLayoutState,
    endInset: Dp,
): Modifier =
    layout { measurable, constraints ->
        geometry.railWidth = constraints.maxWidth - PanelTokens.railInset.roundToPx() - endInset.roundToPx()
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
