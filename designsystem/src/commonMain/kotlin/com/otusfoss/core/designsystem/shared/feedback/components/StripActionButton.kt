package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens

/**
 * The button slot of a strip showing [action]. One button stays while its action changes, so focus
 * stays on it, and [guardsSwaps] keeps presses to the action they were meant for. An action that
 * goes fades out, taking no taps and unheard by screen readers, then leaves the slot empty.
 */
@Composable
internal fun rememberStripButton(action: UiAction?): @Composable () -> Unit {
    var last by remember { mutableStateOf(action) }
    SideEffect { if (action != null) last = action }
    val presence by animateFloatAsState(if (action != null) 1f else 0f, motionTween(MotionSpeed.Fast))
    val timeout = LocalViewConfiguration.current.doubleTapTimeoutMillis
    val presses = remember { SwapPresses(action?.label) }
    LaunchedEffect(action?.label) { presses.take(action?.label, timeout) }
    val shown = action ?: last.takeIf { presence > 0f }
    val gone = action == null
    val label by rememberUpdatedState(shown?.label)
    return {
        if (shown != null) {
            StripButton(
                shown.label,
                shown.symbol,
                StripTokens.buttonHeight,
                onClick = { if (presses.runs(shown.label) && !gone) shown.onClick() },
                modifier =
                    Modifier
                        .alpha(presence)
                        .guardsSwaps(presses) { label }
                        .then(if (gone) Modifier.clearAndSetSemantics {} else Modifier),
                minWidth = StripTokens.buttonMinWidth,
                maxLabelWidth = Dp.Unspecified,
            )
        }
    }
}
