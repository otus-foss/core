package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.feedback.elements.RefreshIndicator
import com.otusfoss.core.designsystem.shared.swipe.components.ThresholdHaptic
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.tokens.feedback.RefreshTokens
import kotlinx.coroutines.launch

/**
 * Pulling [content] down past a fixed threshold runs [onRefresh] on release. The content moves down
 * with the pull and a [RefreshIndicator] grows in the room above it. A haptic marks the threshold.
 * While [refreshing] the room stays open for the indicator, and the content still works.
 * Content must scroll vertically, even when it is short, so the pull reaches this container.
 * [indicatorInset] starts the room below chrome drawn over the content's top.
 *
 * Without a pull, F5, the refresh key, or Ctrl or Command with R refreshes while something in
 * [content] has focus, and the list rows in it offer Refresh to screen readers and switches.
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
public fun PullToRefresh(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorInset: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val state = remember(density) { PullState(with(density) { RefreshTokens.threshold.toPx() }) }
    val rest = with(density) { RefreshTokens.restOffset.toPx() }
    val motionScale = LocalMotionScale.current
    val scope = rememberCoroutineScope()
    val running by rememberUpdatedState(refreshing)
    val refresh by rememberUpdatedState(onRefresh)
    LaunchedEffect(state, refreshing) { state.settle(if (refreshing) rest else 0f, motionScale) }
    ThresholdHaptic(state.armed)
    val again = { if (!running) refresh() }
    val action =
        remember {
            CustomAccessibilityAction("Refresh") {
                again()
                true
            }
        }
    Box(
        // Moved content stays inside its own page.
        modifier
            .clipToBounds()
            .onKeyEvent { event ->
                val asks = event.type == KeyEventType.KeyDown && event.asksToRefresh
                if (asks) again()
                asks
            }.pullRefresh(
                onPull = { if (running) 0f else state.pull(it) },
                onRelease = { velocity ->
                    val armed = state.armed
                    val pulled = state.release()
                    if (armed) refresh()
                    // A refresh that starts takes this slide over and leaves the content at its room.
                    if (pulled) scope.launch { state.settle(0f, motionScale) }
                    if (pulled) velocity.coerceAtLeast(0f) else 0f
                },
            ),
    ) {
        Box(Modifier.graphicsLayer { translationY = state.offset }) {
            CompositionLocalProvider(LocalRefreshAction provides action, content = content)
        }
        RefreshIndicator(
            progress = { state.progress },
            refreshing = refreshing,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = indicatorInset)
                    .graphicsLayer {
                        // In the middle of the room, and never larger than it.
                        translationY = (state.offset - size.height) / 2
                        scaleX = (state.offset / size.height).coerceIn(0f, 1f)
                        scaleY = scaleX
                    },
        )
    }
}

private val KeyEvent.asksToRefresh: Boolean
    get() = key == Key.F5 || key == Key.Refresh || (key == Key.R && (isCtrlPressed || isMetaPressed))

/** The refresh of the [PullToRefresh] around a row, which the row lists beside its own actions. */
internal val LocalRefreshAction = compositionLocalOf<CustomAccessibilityAction?> { null }
