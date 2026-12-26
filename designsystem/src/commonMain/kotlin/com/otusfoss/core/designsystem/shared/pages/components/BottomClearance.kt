package com.otusfoss.core.designsystem.shared.pages.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupPositionProvider
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens

/**
 * How far up from the window's bottom the bars on screen reach, so parts that float over every
 * page, such as toasts, can sit above them. Each
 * [ActionBarHost][com.otusfoss.core.designsystem.shared.actionbar.components.ActionBarHost] with a bar
 * and each page with a footer reports its height here while it is composed. Provide one with
 * [LocalBottomClearance] around the pages and what floats over them.
 */
@Stable
public class BottomClearance {
    private val heights = mutableStateMapOf<Any, Dp>()

    /** The highest bar on screen, or 0 dp without one; while a page slides in, both pages' bars count. */
    public val height: Dp get() = heights.values.maxOrNull() ?: 0.dp

    /** The key of the bar that is [height] high, or null without one. */
    internal val highest: Any? get() = heights.maxByOrNull { it.value }?.key

    internal fun report(
        key: Any,
        height: Dp,
    ) {
        heights[key] = height
    }

    internal fun remove(key: Any) {
        heights.remove(key)
    }
}

public val LocalBottomClearance: ProvidableCompositionLocal<BottomClearance?> =
    staticCompositionLocalOf { null }

/**
 * Reports a bar's top edge and the [ActionBarTokens.barInset] above it to the [LocalBottomClearance]
 * until the bar leaves the composition. Use it on the bar itself, inside the padding around it. A part
 * that can fill the window keeps [free] of its top for what floats, which then covers the part's own top.
 */
@Composable
internal fun Modifier.reportClearance(free: Dp = 0.dp): Modifier {
    val clearance = LocalBottomClearance.current ?: return this
    val key = remember { Any() }
    val density = LocalDensity.current
    DisposableEffect(clearance) { onDispose { clearance.remove(key) } }
    // Measured from the window's bottom, since padding around the bar, such as for the system
    // bars, keeps its own size from saying how high it reaches. Not boundsInRoot: a bar clipped
    // out of view, such as the list's under an open message, has empty bounds at the top and
    // would claim the whole height.
    return onGloballyPositioned {
        val window = it.findRootCoordinates().size.height
        val reach = window - it.positionInRoot().y
        with(density) { clearance.report(key, minOf(reach.toDp() + ActionBarTokens.barInset, window.toDp() - free)) }
    }
}

/**
 * Places a floating part as low as it can go: [ActionBarTokens.barInset] above the frontmost bar
 * in [LocalBottomClearance], or above the navigation bar and keyboard when no bar is on screen.
 * It follows a bar that moves, and eases over to the next one at the normal speed. Over a bar, anything it
 * draws below the bar's top edge is hidden, as if behind the bar. Use it on a part aligned to the window's bottom.
 */
@Composable
internal fun Modifier.aboveBottomBars(): Modifier {
    val bars = LocalBottomClearance.current?.let { followed(it) } ?: 0.dp
    val edge =
        WindowInsets.navigationBars
            .union(WindowInsets.ime)
            .asPaddingValues()
            .calculateBottomPadding() + ActionBarTokens.barInset
    val bottom = maxOf(bars, edge)
    if (bars == 0.dp) return padding(bottom = bottom)
    // What sinks past the bar's top edge, such as a leaving toast, goes behind the bar.
    return behindBar(bars - ActionBarTokens.barInset).padding(bottom = bottom)
}

/**
 * The height of [clearance] for a part that floats over it. It is exact while the same bar is the highest,
 * so the part moves with that bar. When another one takes over, the difference between the two eases out.
 */
@Composable
private fun followed(clearance: BottomClearance): Dp {
    val bars = clearance.height
    val shown = remember { ShownHeight(bars) }
    val rest = remember(clearance.highest) { Animatable(shown.height - bars, Dp.VectorConverter) }
    val spec = motionTween<Dp>(MotionSpeed.Normal)
    LaunchedEffect(rest) { rest.animateTo(0.dp, spec) }
    val height = bars + rest.value
    SideEffect { shown.height = height }
    return height
}

/** The [height] that the last frame showed. */
private class ShownHeight(
    var height: Dp,
)

/**
 * Hides what is drawn below a bar's top edge, as if it went behind the bar. The edge is [up] from the
 * content's bottom, or under it when negative. The other sides cut nothing.
 */
internal fun Modifier.behindBar(up: Dp): Modifier =
    drawWithContent {
        clipRect(-size.width, -size.height, size.width * 2, size.height - up.toPx()) {
            this@drawWithContent.drawContent()
        }
    }

/**
 * Places a popup in the part of the window above the frontmost bar in [LocalBottomClearance]. A popup's
 * window ends at the keyboard, but knows nothing of a bar that floats above it. Use it for a popup that
 * leaves the page usable, such as suggestions while typing, so it covers none of the bar's buttons.
 */
@Composable
internal fun PopupPositionProvider.aboveBottomBars(): PopupPositionProvider {
    val clearance = LocalBottomClearance.current ?: return this
    val window = LocalWindowInfo.current.containerSize.height
    val density = LocalDensity.current
    return remember(this, clearance, window, density) {
        AboveBars(this) {
            val bars = clearance.height
            if (bars == 0.dp) window else window - with(density) { (bars - ActionBarTokens.barInset).roundToPx() }
        }
    }
}

/** [position] in a window that ends at [barsTop] where that is higher. A bar that moves places the popup again. */
private class AboveBars(
    private val position: PopupPositionProvider,
    private val barsTop: () -> Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ) = position.calculatePosition(
        anchorBounds,
        IntSize(windowSize.width, minOf(windowSize.height, barsTop())),
        layoutDirection,
        popupContentSize,
    )
}
