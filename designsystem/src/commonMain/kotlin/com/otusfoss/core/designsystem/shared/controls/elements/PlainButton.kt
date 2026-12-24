package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.material.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A wide button without a fill, for the second thing to do at the end of a sheet, such as "Test
 * connection" under a form or "Changelog" under "Install update".
 */
@Composable
public fun PlainButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    ProvideTextStyle(panelTextStyle()) {
        TextAction(label, onClick, SheetTokens.inset, modifier.wideButtonSize(), enabled = enabled)
    }
}
