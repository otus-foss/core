package com.otusfoss.core.designsystem.shared.sidebar.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.rows.components.RowDensity
import com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarBadge
import com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarDetail
import com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarEntry
import com.otusfoss.core.designsystem.shared.sidebar.elements.sidebarRow
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * A sidebar destination that stands out as a card, such as Mail's Inbox or Calendar's
 * Invitations: icon, a SemiBold label, and at the end a quiet [count], or a [badge] for something
 * that waits for the user. It has a `bgRegular` fill, or `selectedFill` while it is the current
 * destination. It spans the full width, like a [SidebarEntry], so its icon and count line up with
 * theirs. [RowDensity.Regular] is for a card that stands alone above a list: taller, with a label
 * of normal weight. In a SidebarMailboxGrid, a SidebarMailboxTile takes its place.
 */
@Composable
public fun SidebarCardEntry(
    label: String,
    icon: DrawableResource,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: String? = null,
    badge: String? = null,
    density: RowDensity = RowDensity.Compact,
) {
    val interactions = remember { MutableInteractionSource() }
    val fill = if (selected) OtusColors.selectedFill else OtusColors.bgRegular
    val compact = density == RowDensity.Compact
    val height = if (compact) SidebarTokens.inboxHeight else SidebarTokens.cardHeight
    val weight = if (compact) FontWeight.SemiBold else FontWeight.Normal
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .selectable(selected, interactions, indication = null, role = Role.Tab, onClick = onClick)
            .sidebarRow(fill, interactions)
            .padding(horizontal = SidebarTokens.entryPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SidebarTokens.entryPadding),
    ) {
        Symbol(icon)
        FadingText(label, Modifier.weight(1f), OtusColors.text1, TextUnit.Unspecified, weight)
        count?.let { SidebarDetail(it) }
        badge?.let { SidebarBadge(it, surface = fill) }
    }
}
