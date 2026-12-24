package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration

/**
 * Gives a sideways swipe on [field] to what is around it, such as a swipe row or a drawer, while
 * [yields]. A state-based text field takes a drag even with nothing to scroll, so it is made to
 * wait for a longer one and whatever is around it claims the swipe first. Selection handles sit
 * in windows of their own and keep the usual distance.
 */
@Composable
internal fun YieldSwipes(
    yields: Boolean,
    field: @Composable () -> Unit,
) {
    val usual = LocalViewConfiguration.current
    val patient =
        remember(usual) {
            object : ViewConfiguration by usual {
                override val touchSlop: Float get() = usual.touchSlop * PATIENCE
            }
        }
    CompositionLocalProvider(LocalViewConfiguration provides if (yields) patient else usual, content = field)
}

/** Far enough that even a fast swipe passes the usual distance in an event before this one. */
private const val PATIENCE = 4
