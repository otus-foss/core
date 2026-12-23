package com.otusfoss.core.designsystem.mail.sidebar.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.LeadingSymbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarBadge
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * One mailbox in a [com.otusfoss.core.designsystem.mail.sidebar.components.SidebarMailboxGrid], equally
 * tall at every size. A [SidebarTileSize.Small] tile shows [icon] over a small [label], with
 * [count] in a badge on the icon's top-end corner. A wider tile shows them in one line, with the
 * badge at the end. A label too long for its tile fades out at its right edge. The caller shortens a
 * large count, such as "999+". The current mailbox gets a `selectedFill` fill.
 */
@Composable
public fun SidebarMailboxTile(
    label: String,
    icon: DrawableResource,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: String? = null,
    size: SidebarTileSize = SidebarTileSize.Small,
) {
    val interactions = remember { MutableInteractionSource() }
    val shape = SmoothCornerShape(SidebarTokens.entryRadius)
    val fill = if (selected) OtusColors.selectedFill else OtusColors.bgRegular
    val surface =
        modifier
            .fillMaxWidth()
            // Every size is as tall as a Small tile, so rows of mixed sizes line up.
            .heightIn(min = SidebarTokens.tileHeight)
            .selectable(selected, interactions, indication = null, role = Role.Tab, onClick = onClick)
            // Inner semantics are replaced; the click and selected state above stay.
            .clearAndSetSemantics { contentDescription = listOfNotNull(label, count).joinToString(", ") }
            .clip(shape)
            .background(fill)
            .controlPressFeedback(interactions, shape)
    if (size == SidebarTileSize.Small) {
        Column(
            surface,
            verticalArrangement = Arrangement.spacedBy(SidebarTokens.tileLabelGap, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box {
                LeadingSymbol(icon)
                // A zero-size anchor on the icon's corner centers the badge there without resizing the icon.
                Box(Modifier.align(Alignment.TopEnd).size(0.dp).wrapContentSize(unbounded = true)) {
                    count?.let { SidebarBadge(it, surface = fill) }
                }
            }
            FadingText(
                label,
                Modifier.padding(horizontal = SidebarTokens.inset),
                fontSize = SidebarTokens.tileLabelSize,
                lineHeight = SidebarTokens.tileLabelLineHeight,
            )
        }
    } else {
        Row(
            surface.padding(horizontal = SidebarTokens.entryPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SidebarTokens.entryPadding),
        ) {
            LeadingSymbol(icon)
            FadingText(label, Modifier.weight(1f))
            count?.let { SidebarBadge(it, surface = fill) }
        }
    }
}
