package com.otusfoss.core.designsystem.mail.folders.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.elements.ChipFrame
import com.otusfoss.core.designsystem.shared.controls.elements.ChipLayout
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import org.jetbrains.compose.resources.DrawableResource

/**
 * A place to move mail to with one tap, such as Inbox or Archive in the Move to sheet. Its label is
 * smaller than a chip's, so a row of them leaves room for the sort button at its end. A long label
 * ends in an ellipsis. A non-null [selected] makes it a toggle, filled with the accent while on, as in the
 * Folders sheet, where it adds mail to the folder.
 */
@Composable
public fun DestinationPill(
    label: String,
    icon: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
) {
    ChipFrame(
        onClick,
        modifier,
        selected = selected,
        enabled = true,
        layout = ChipLayout(start = ControlTokens.chipEnd),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(ControlTokens.chipIconGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Symbol(icon, size = ControlTokens.chipIconSize)
            FadingText(label, Modifier.weight(1f, fill = false), fontSize = TypeScale.label)
        }
    }
}
