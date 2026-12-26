package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens

/**
 * A pill that acts, such as "Try again", with an optional [leading] icon, filled with [fill], or like
 * the chips beside it. Screen readers read [description].
 */
@Composable
public fun ButtonPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String = label,
    fill: Color? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    ChipFrame(
        onClick,
        modifier.semantics { contentDescription = description },
        selected = null,
        enabled = true,
        fill = fill,
        layout = if (leading == null) ChipLayout(start = ControlTokens.chipEnd) else ChipLayout(),
    ) {
        leading?.invoke()
        ChipText(label)
    }
}
