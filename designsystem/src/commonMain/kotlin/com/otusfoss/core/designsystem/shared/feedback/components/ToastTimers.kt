package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.platform.AccessibilityManager
import androidx.compose.ui.platform.LocalAccessibilityManager
import kotlinx.coroutines.flow.collectLatest

/**
 * Advances every timer once per frame while a toast that can time out is on screen; sticky toasts
 * alone ask for no frames. Screen reader users get the longer time Android recommends for content
 * with controls.
 */
@Composable
internal fun RunTimers(state: ToastState) {
    val accessibility by rememberUpdatedState(LocalAccessibilityManager.current)
    LaunchedEffect(state) {
        snapshotFlow { state.entries.any { !it.leaving && !it.message.sticky } }.collectLatest { active ->
            if (!active) return@collectLatest
            var last = withFrameMillis { it }
            while (true) {
                val now = withFrameMillis { it }
                state.tick(now - last) { accessibility.timeout(it) }
                last = now
            }
        }
    }
}

private fun AccessibilityManager?.timeout(message: ToastMessage): Long =
    this?.takeUnless { message.fixedDuration }?.calculateRecommendedTimeoutMillis(
        baseTimeout(message),
        containsIcons = message.action != null,
        containsText = true,
        containsControls = message.action != null,
    ) ?: baseTimeout(message)
