package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens

/**
 * A strip's button showing [action]. One button stays while its action changes, so focus stays on
 * it, and [guardsSwaps] keeps presses to the action they were meant for.
 */
@Composable
internal fun StripActionButton(action: UiAction) {
    val timeout = LocalViewConfiguration.current.doubleTapTimeoutMillis
    val presses = remember { SwapPresses(action.label) }
    LaunchedEffect(action.label) { presses.take(action.label, timeout) }
    val label by rememberUpdatedState(action.label)
    StripButton(
        action.label,
        action.symbol,
        StripTokens.buttonHeight,
        onClick = { if (presses.runs(action.label)) action.onClick() },
        modifier = Modifier.guardsSwaps(presses) { label },
        minWidth = StripTokens.buttonMinWidth,
        maxLabelWidth = Dp.Unspecified,
    )
}
