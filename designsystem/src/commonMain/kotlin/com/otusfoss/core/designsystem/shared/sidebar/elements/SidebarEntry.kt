package com.otusfoss.core.designsystem.shared.sidebar.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.ExpandChevron
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.LeadingSymbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.rows.elements.nestIndent
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * One destination row: icon, then name, then [trailing], such as a [SidebarDetail] or a
 * [SidebarExpandButton]. Nested entries are indented by [depth]. The current destination is
 * highlighted. Rows are [SidebarTokens.entryHeight] tall and follow each other without gaps.
 */
@Composable
public fun SidebarEntry(
    label: String,
    icon: DrawableResource,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    depth: Int = 0,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    SidebarRow(selected, onClick, modifier) {
        Box(Modifier.nestIndent(SidebarTokens.nestIndent, depth)) { LeadingSymbol(icon, SidebarTokens.iconSize) }
        FadingText(label, Modifier.weight(1f), OtusColors.text1)
        trailing()
    }
}

/**
 * The surface and touches of a destination row, highlighted while [selected]. A long press calls
 * [onLongClick]. [endInset] is the room after its last part, which a button brings along itself.
 */
@Composable
internal fun SidebarRow(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    endInset: Dp = SidebarTokens.entryPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = SidebarTokens.entryHeight)
            .semantics { this.selected = selected }
            .combinedClickable(
                interactions,
                indication = null,
                role = Role.Tab,
                onLongClick = onLongClick,
                onClick = onClick,
            ).sidebarRow(if (selected) OtusColors.selectedFill else Color.Transparent, interactions)
            .padding(start = SidebarTokens.entryPadding, end = endInset),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SidebarTokens.iconGap),
        content = content,
    )
}

/** A sidebar row's surface, rounded and filled with [fill], showing presses from [interactions]. */
@Composable
internal fun Modifier.sidebarRow(
    fill: Color,
    interactions: MutableInteractionSource,
): Modifier {
    val shape = SmoothCornerShape(SidebarTokens.entryRadius)
    return clip(shape).background(fill).controlPressFeedback(interactions, shape)
}

/**
 * Shows or hides the nested entries of the [SidebarEntry] named [label]. Its touch area is 48 dp
 * wide and as tall as a [SidebarEntry], so it never makes a row taller.
 */
@Composable
public fun SidebarExpandButton(
    label: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(Sizes.touchTarget, SidebarTokens.entryHeight)
            .semantics { contentDescription = if (expanded) "Collapse $label" else "Expand $label" }
            .toggleable(
                expanded,
                interactions,
                indication = null,
                role = Role.Button,
                onValueChange = onExpandedChange,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(SidebarTokens.expandButton).controlPressFeedback(interactions),
            contentAlignment = Alignment.Center,
        ) { ExpandChevron(expanded) }
    }
}

/**
 * Short `text2` text in the sidebar, such as the unread count at the end of a [SidebarEntry], or a
 * header's subtitle.
 */
@Composable
public fun SidebarDetail(
    text: String,
    modifier: Modifier = Modifier,
) {
    FadingText(
        text,
        modifier,
        OtusColors.text2,
        SidebarTokens.detailSize,
        lineHeight = SidebarTokens.detailLineHeight,
    )
}
