package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.util.lerp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.otusfoss.core.designsystem.shared.controls.elements.GrabHandle
import com.otusfoss.core.designsystem.shared.pages.components.ignoreTouches
import com.otusfoss.core.designsystem.shared.swipe.components.DismissRule
import com.otusfoss.core.designsystem.shared.swipe.components.settleBack
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.toPath
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * The control panel unfolded into a surface for a task, such as filters or the account switcher.
 * It grows down from the panel's [collapsedHeight] on the same full-bleed surface over a scrim,
 * with a grab handle at its bottom. Place it where the control panel sits, inside the content of an
 * [ActionBarHost][com.otusfoss.core.designsystem.shared.actionbar.components.ActionBarHost], so the
 * page's bar stays bright above the scrim; [modifier] sets the room it may fill.
 *
 * While [open] it handles system back; back, a tap on the scrim, and an upward swipe call
 * [onDismiss]. The [header], usually a [PanelSheetHeader] in the panel's own header
 * row, stays in place and fades in over the panel's; the [content] below it fades in while it
 * slides down.
 */
@Composable
public fun PanelSheet(
    open: Boolean,
    collapsedHeight: Dp,
    onDismiss: () -> Unit,
    header: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val progress by animateFloatAsState(
        if (open) 1f else 0f,
        motionTween(MotionSpeed.Normal, if (open) MotionCurve.Enter else MotionCurve.Exit),
        label = "Panel sheet",
    )
    if (!open && progress == 0f) return
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = open,
        onBackCompleted = onDismiss,
    )
    Box(Modifier.fillMaxSize()) {
        // Taps only: the scrim is not a control screen readers should stop on.
        Box(
            Modifier
                .fillMaxSize()
                .panelDim { progress }
                .pointerInput(onDismiss) { detectTapGestures { onDismiss() } },
        )
        SheetSurface(open, progress, collapsedHeight, onDismiss, modifier) {
            Box(Modifier.graphicsLayer { alpha = progress }) { header() }
            // Not filling, so the handle keeps its place below content that fills the room.
            Column(
                Modifier.weight(1f, fill = false).graphicsLayer {
                    alpha = progress
                    translationY = (progress - 1f) * PanelTokens.sheetContentSlide.toPx()
                },
            ) {
                CompositionLocalProvider(LocalOnSurface provides true) { content() }
            }
            PanelHandle()
        }
    }
}

/**
 * The first row of a [PanelSheet], in the control panel's header place below the status bar: the
 * [navigation] button, the [content], such as a title, and [actions] at the end, such as Reset.
 */
@Composable
public fun PanelSheetHeader(
    navigation: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Box(modifier) { PanelHeader(navigation, HeaderAction(null, shown = false), actions, content) }
}

@Composable
private fun SheetSurface(
    open: Boolean,
    progress: Float,
    collapsedHeight: Dp,
    onDismiss: () -> Unit,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val sheet = remember(scope) { SheetLift(scope) }
    sheet.closeDistance = with(density) { PanelTokens.sheetCloseSwipe.toPx() }
    sheet.closeFling = with(density) { PanelTokens.sheetCloseFling.toPx() }
    sheet.motionScale = LocalMotionScale.current
    sheet.onDismiss = onDismiss
    // Opened again while it folds away, it has no lift left to keep.
    LaunchedEffect(open) { if (open) sheet.rest() }
    Box(modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .leaving(!open)
                // The lift eases out as the sheet folds, so the edge goes on from where it was let go.
                .graphicsLayer { translationY = sheet.lift * progress }
                .semantics { traversalIndex = -1f }
                .nestedScroll(sheet.connection)
                .draggable(
                    rememberDraggableState(sheet::move),
                    Orientation.Vertical,
                    onDragStopped = { velocity -> sheet.settle(velocity) },
                ).panelEdge()
                // The surface comes first, so it takes the growing height.
                .grownTo(progress, collapsedHeight)
                // Taps on the panel's own space must not reach the scrim below.
                .pointerInput(Unit) { detectTapGestures { } },
        ) { OnPanel { content() } }
    }
}

/** A sheet on its way out takes no tap or key, and screen readers no longer find what is in it. */
private fun Modifier.leaving(leaving: Boolean): Modifier =
    if (!leaving) this else ignoreTouches(true).onPreviewKeyEvent { true }.clearAndSetSemantics {}

/**
 * How far the user lifts a panel sheet toward closing it, by dragging it or swiping its content.
 * Content that scrolls hands the swipe to the sheet once it reaches its end, and takes it back as
 * the sheet returns, so a long list still closes with a swipe or a flick up. A new swipe stops the
 * sheet settling back.
 */
private class SheetLift(
    private val scope: CoroutineScope,
) {
    var lift by mutableFloatStateOf(0f)
        private set
    var closeDistance = 0f
    var closeFling = 0f
    var motionScale = 1f
    var onDismiss: () -> Unit = {}
    private var returning: Job? = null

    fun move(delta: Float) {
        returning?.cancel()
        lift = (lift + delta).coerceAtMost(0f)
    }

    fun settle(velocity: Float) {
        returning?.cancel()
        if (DismissRule(closeDistance, closeFling).dismisses(-lift, -velocity)) onDismiss() else rest()
    }

    fun rest() {
        returning?.cancel()
        returning = scope.launch { settleBack(lift, motionScale) { lift = it } }
    }

    val connection: NestedScrollConnection =
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (lift >= 0f || available.y <= 0f) return Offset.Zero
                val step = available.y.coerceAtMost(-lift)
                move(step)
                return Offset(0f, step)
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source != NestedScrollSource.UserInput || available.y >= 0f) return Offset.Zero
                move(available.y)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (lift >= 0f) return Velocity.Zero
                settle(available.y)
                return available
            }
        }
}

/**
 * The control panel's full-bleed surface on any shape that grows from it: square at the top and
 * sides, rounded at the bottom corners, and outlined along the bottom edge only.
 */
internal fun Modifier.panelEdge(): Modifier =
    clip(PanelTokens.bottomShape).drawBehind {
        val border = Sizes.borderWidth.toPx()
        val edge = Rect(-border, -border, size.width + border, size.height - border / 2)
        drawRect(OtusColors.bgDark)
        // Drawn past the top and sides, which the clip cuts away, so only the bottom stroke shows.
        clipRect {
            drawPath(
                PanelTokens.bottomShape.toPath(edge, layoutDirection, this),
                OtusColors.surfaceEdge,
                style = Stroke(border),
            )
        }
    }

/** Lays the surface out as tall as its contents at [progress] 1, and [collapsedHeight] at 0. */
private fun Modifier.grownTo(
    progress: Float,
    collapsedHeight: Dp,
): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minHeight = 0))
        val start = collapsedHeight.roundToPx().coerceAtMost(placeable.height)
        val height = lerp(start.toFloat(), placeable.height.toFloat(), progress).roundToInt()
        layout(placeable.width, height) { placeable.place(0, 0) }
    }

/** The grab handle at the bottom of a panel's room or sheet. */
@Composable
internal fun ColumnScope.PanelHandle() {
    GrabHandle(
        Modifier
            .align(Alignment.CenterHorizontally)
            .padding(top = PanelTokens.handleTop, bottom = PanelTokens.handleBottom),
    )
}
