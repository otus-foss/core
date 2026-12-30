package com.otusfoss.core.designsystem.mail.sidebar.elements

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.CountBadge
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.LeadingSymbol
import com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarBadge
import com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarEntry
import com.otusfoss.core.designsystem.shared.sidebar.elements.sidebarRow
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * One mailbox in a [com.otusfoss.core.designsystem.mail.sidebar.components.SidebarMailboxGrid]. A
 * [SidebarTileSize.Small] tile shows [icon] over a small [label], with [count] in a badge on the
 * icon's top-end corner. A wider tile is a [SidebarEntry] with the badge at its end. A label too long
 * for its tile fades out. The caller shortens a large count, such as "999+". Only the current mailbox
 * has a fill.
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
    if (size == SidebarTileSize.Small) {
        SmallTile(label, icon, selected, onClick, modifier, count)
    } else {
        SidebarEntry(label, icon, selected, onClick, modifier) { count?.let { CountBadge(it) } }
    }
}

@Composable
private fun SmallTile(
    label: String,
    icon: DrawableResource,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    count: String?,
) {
    val interactions = remember { MutableInteractionSource() }
    Column(
        modifier
            .fillMaxWidth()
            .heightIn(min = SidebarTokens.tileHeight)
            .selectable(selected, interactions, indication = null, role = Role.Tab, onClick = onClick)
            .sidebarRow(if (selected) OtusColors.selectedFill else Color.Transparent, interactions),
        verticalArrangement = Arrangement.spacedBy(SidebarTokens.tileLabelGap, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            LeadingSymbol(icon, SidebarTokens.iconSize)
            // A zero-size anchor on the icon's corner centers the badge there without resizing the icon.
            Box(Modifier.align(Alignment.TopEnd).size(0.dp).wrapContentSize(unbounded = true)) {
                count?.let { SidebarBadge(it, surface = if (selected) OtusColors.selectedFill else OtusColors.bgDark) }
            }
        }
        FadingText(
            label,
            Modifier.padding(horizontal = SidebarTokens.inset),
            if (selected) OtusColors.text1 else OtusColors.text2,
            SidebarTokens.detailSize,
            lineHeight = SidebarTokens.detailLineHeight,
        )
    }
}
