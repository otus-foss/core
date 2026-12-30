package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * The dim over a page while its [expansion] stands out, deepening as the panel grows to its first
 * stop. A tap on it brings the panel back. Place it between the page and its control panel.
 */
@Composable
public fun PanelScrim(
    expansion: PanelExpansion,
    modifier: Modifier = Modifier,
) {
    if (!expansion.expanded) return
    // Taps only: the scrim is not a control screen readers should stop on.
    Box(
        modifier
            .fillMaxSize()
            .panelDim { expansion.position.coerceAtMost(1f) }
            .pointerInput(expansion) { detectTapGestures { expansion.collapse() } },
    )
}

/**
 * Dims what is under the element as far as [strength] says, from 0 to 1. It reaches the window's
 * bottom, past the inset that a page keeps clear of the navigation bar.
 */
@Composable
internal fun Modifier.panelDim(strength: () -> Float): Modifier {
    val inset = WindowInsets.safeDrawing.getBottom(LocalDensity.current)
    return drawBehind {
        drawRect(
            OtusColors.scrim,
            size = size.copy(height = size.height + inset),
            alpha = SheetTokens.SCRIM_ALPHA * strength(),
        )
    }
}
