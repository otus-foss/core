package com.otusfoss.core.designsystem.shared.sidebar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.SurfaceSide
import com.otusfoss.core.designsystem.theme.shapes.surfaceEdge
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens
import kotlinx.coroutines.launch

/**
 * App-independent navigation sidebar: a [header], such as [SidebarHeader], over the scrolling
 * [content], over a [footer], such as [SidebarFooter], that stays at the bottom. [title] names
 * the pane for screen readers. It is 340 dp wide, or narrower when that would leave less than
 * 56 dp of the page visible. It half-opens from the leading edge over the current page, and a
 * swipe back toward that edge closes it. Wrap the page in [SidebarSwipeArea] to open it by swiping.
 */
@Composable
public fun Sidebar(
    state: SidebarState,
    title: String,
    header: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    footer: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val motionScale = LocalMotionScale.current
    SideEffect { state.motionScale = motionScale }
    val close: () -> Unit = { scope.launch { state.close() } }
    // Added as it opens, so it comes after the page's own handler, which would take back first.
    if (state.isOpen) {
        NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = close)
    }
    val showing = state.isOpen || state.progress > 0f
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    // A focused field, such as search, would keep the keyboard over the sidebar.
    LaunchedEffect(showing) {
        if (showing) {
            focusManager.clearFocus()
            keyboard?.hide()
        }
    }
    // One progress value drives the slide and the scrim, so a swipe or a reversal mid-way stays continuous.
    if (!showing) return
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val flingThreshold = with(LocalDensity.current) { SidebarTokens.flingVelocity.toPx() }
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .draggable(
                rememberDraggableState { state.dragBy(it * sign) },
                Orientation.Horizontal,
                onDragStarted = { state.stop() },
                onDragStopped = { state.settle(it * sign, flingThreshold) },
            ),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = state.progress }
                .background(OtusColors.scrim.copy(alpha = SidebarTokens.SCRIM_ALPHA))
                .semantics { contentDescription = "Close navigation" }
                .clickable(
                    remember { MutableInteractionSource() },
                    indication = null,
                    enabled = state.isOpen,
                    onClick = close,
                ),
        )
        Box(
            Modifier
                .fillMaxHeight()
                .width(sidebarWidth(maxWidth))
                .takesKeyboardFocus()
                .onSizeChanged { state.widthPx = it.width.toFloat() }
                .graphicsLayer {
                    // Slide fully past the leading screen edge.
                    translationX = -sign * size.width * (1f - state.progress)
                },
        ) {
            SidebarSurface(title, header, footer, content)
        }
    }
}

/** Takes a keyboard's focus as this comes on show, so it goes on in here and not on the covered page. */
@Composable
private fun Modifier.takesKeyboardFocus(): Modifier {
    val input = LocalInputModeManager.current
    val requester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (input.inputMode != InputMode.Keyboard) return@LaunchedEffect
        // Placed by the next frame.
        withFrameNanos {}
        requester.requestFocus()
    }
    return focusRequester(requester).focusGroup()
}

/** The sidebar's width where [available] is the room for it and the page. */
internal fun sidebarWidth(available: Dp): Dp = min(SidebarTokens.width, available - SidebarTokens.pageVisible)

/** Flush with the top, leading, and bottom screen edges, so only the corners at the open side round. */
private val sidebarShape =
    SmoothCornerShape(
        topStart = CornerSize(0.dp),
        topEnd = CornerSize(CornerTokens.page),
        bottomEnd = CornerSize(CornerTokens.page),
        bottomStart = CornerSize(0.dp),
    )

/** The trailing edge sits mid-screen, so it needs no system-bar or cutout padding. */
private val sidebarInsetSides = WindowInsetsSides.Top + WindowInsetsSides.Bottom + WindowInsetsSides.Start

@Composable
private fun SidebarSurface(
    title: String,
    header: @Composable () -> Unit,
    footer: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        Modifier.fillMaxSize().semantics { paneTitle = title },
        sidebarShape,
        color = OtusColors.bgDark,
        contentColor = OtusColors.text1,
    ) {
        Column(
            Modifier
                .surfaceEdge(sidebarShape, setOf(SurfaceSide.End))
                .windowInsetsPadding(WindowInsets.safeDrawing.only(sidebarInsetSides)),
        ) {
            header()
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SidebarTokens.inset)
                    .padding(bottom = SidebarTokens.inset),
                content = content,
            )
            Box(Modifier.padding(horizontal = SidebarTokens.inset)) { footer() }
        }
    }
}
