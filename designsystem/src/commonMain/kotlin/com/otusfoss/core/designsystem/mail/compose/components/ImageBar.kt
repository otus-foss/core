package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_more_horiz
import com.otusfoss.core.designsystem.shared.actionbar.components.LocalBarParts
import com.otusfoss.core.designsystem.shared.controls.components.SegmentedToggle
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.overlays.components.OptionsItem
import com.otusfoss.core.designsystem.shared.overlays.components.OptionsMenu
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * The bottom bar while an image is selected, where the page's bar sits: the [sizing]'s presets,
 * none chosen while the width is free, and ⋯, which opens the image's [options] above the bar.
 * The accent ✓ in the primary's place runs [onDone]. Inside a
 * [BarMorph][com.otusfoss.core.designsystem.shared.actionbar.components.BarMorph], the group and ✓ move
 * into the other bar's parts.
 */
@Composable
public fun ImageBar(
    sizing: ImageSizing,
    options: List<OptionsItem>,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val parts = LocalBarParts.current
    Row(
        modifier.fillMaxWidth().height(ActionBarTokens.height),
        horizontalArrangement = Arrangement.spacedBy(ActionBarTokens.gap),
    ) {
        Row(
            parts.group
                .weight(1f)
                .fillMaxHeight()
                .raisedSurface(SmoothCornerShape(ActionBarTokens.radius)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SegmentedToggle(
                sizing.presets.map { it.name },
                selected = sizing.presets.indexOfFirst { it.width == sizing.width },
                onSelect = { sizing.onWidthChange(sizing.presets[it].width) },
                Modifier.weight(1f),
                fontSize = TypeScale.label,
                height = ActionBarTokens.tabHeight + ControlTokens.toggleInset * 2,
                track = Color.Transparent,
            )
            ImageOptions(options)
        }
        Box(parts.primary) {
            CompactSendButton("Done", onDone, enabled = true, icon = Res.drawable.symbol_check)
        }
    }
}

@Composable
private fun ImageOptions(options: List<OptionsItem>) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton("Image options", { open = true }, look = IconButtonLook.Bare) {
            Symbol(Res.drawable.symbol_more_horiz)
        }
        OptionsMenu(options, open) { open = false }
    }
}
