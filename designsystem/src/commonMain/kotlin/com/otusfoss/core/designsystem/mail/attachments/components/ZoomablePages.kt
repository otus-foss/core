package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.theme.tokens.content.ZoomTokens
import kotlin.math.roundToInt

/**
 * A document's [pages] in one column to scroll, pinch, and double tap. A single page is shown whole.
 * Only the pages near the viewport are composed and drawn. [contentPadding] stays free at any zoom, so
 * what floats over the pages covers nothing at their ends.
 */
@Composable
public fun ZoomablePages(
    pages: ZoomPages,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val state = rememberZoomState()
    BoxWithConstraints(modifier.clipToBounds()) {
        val layout = rememberPageLayout(pages.ratios, constraints, contentPadding)
        remember(state, layout) { state.fit(layout) }
        val actions = rememberZoomActions(state)
        val step = with(LocalDensity.current) { ZoomTokens.scrollStep.toPx() }
        PageColumn(
            pages = pages,
            state = state,
            renders = rememberPageRenders(pages, state),
            actions = actions,
            modifier =
                Modifier
                    .fillMaxSize()
                    .zoomScrollSemantics(state, actions)
                    .zoomKeys(state, actions, step)
                    .zoomGestures(actions)
                    .zoomWheel(actions),
        )
    }
}

@Composable
private fun rememberPageLayout(
    ratios: List<Float>,
    constraints: Constraints,
    padding: PaddingValues,
): PageLayout {
    val density = LocalDensity.current
    // Pages never mirror, but the start and end of the padding around them do.
    val direction = LocalLayoutDirection.current
    val insets =
        with(density) {
            val start = padding.calculateStartPadding(direction).toPx()
            val end = padding.calculateEndPadding(direction).toPx()
            PageInsets(
                left = if (direction == LayoutDirection.Ltr) start else end,
                top = padding.calculateTopPadding().toPx(),
                right = if (direction == LayoutDirection.Ltr) end else start,
                bottom = padding.calculateBottomPadding().toPx(),
            )
        }
    val viewport = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
    return remember(ratios, viewport, insets, density) {
        with(density) {
            pageLayout(ratios, viewport, insets, ZoomTokens.pageGap.toPx(), ZoomTokens.pageMaxWidth.toPx())
        }
    }
}

/**
 * The near pages, each measured once at fit and moved by its layer, so zooming and scrolling neither
 * recompose nor measure them again.
 */
@Composable
private fun PageColumn(
    pages: ZoomPages,
    state: ZoomState,
    renders: PageRenders,
    actions: ZoomActions,
    modifier: Modifier = Modifier,
) {
    val near by remember(state) { derivedStateOf { state.layout?.nearPages(state.camera) ?: IntRange.EMPTY } }
    val zooms = rememberZoomAccessibilityActions(state, actions)
    val count = pages.ratios.size
    Layout(
        content = {
            near.filter { it < count }.forEach { index ->
                key(index) {
                    ZoomPage(index, pages.describe(index), renders, state, zooms, Modifier.layoutId(index))
                }
            }
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val layout = state.layout
        val placed =
            measurables.mapNotNull { measurable ->
                val index = measurable.layoutId as Int
                if (layout == null || index >= layout.count) return@mapNotNull null
                val size = Constraints.fixed(layout.width.roundToInt(), layout.heights[index].roundToInt())
                layout.tops[index] to measurable.measure(size)
            }
        layout(constraints.maxWidth, constraints.maxHeight) {
            placed.forEach { (top, page) ->
                // Absolute placement, so a right-to-left screen does not mirror the document.
                page.placeWithLayer(0, 0) {
                    val camera = state.camera
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = camera.scale
                    scaleY = camera.scale
                    translationX = (-camera.x * camera.scale).toFloat()
                    translationY = ((top - camera.y) * camera.scale).toFloat()
                }
            }
        }
    }
}
