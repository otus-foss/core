package com.otusfoss.core.designsystem.shared.sidebar.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_settings
import com.otusfoss.core.designsystem.resources.symbol_unfold_more
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.SilentAvatarStack
import com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarDetail
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * The [Sidebar]'s header: [avatars], [title], and an optional [subtitle], then an unfold button
 * and Settings. Tapping the title or the unfold button calls [onPick], which opens a picker such
 * as a [ListSheet][com.otusfoss.core.designsystem.shared.overlays.components.ListSheet]; [pickLabel] names
 * that action for screen readers. With nothing to choose from, pass null for [onPick]: the title is
 * then plain text and the unfold button is gone. It shares the context panel's header height, so the
 * title lines up with the page title.
 */
@Composable
public fun SidebarHeader(
    title: String,
    avatars: List<ChipAvatar>,
    pickLabel: String,
    onPick: (() -> Unit)?,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(PanelTokens.headerRowHeight)
            .padding(horizontal = SidebarTokens.inset),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeaderTitle(title, subtitle, avatars, pickLabel, onPick, Modifier.weight(1f))
        if (onPick != null) HeaderButton(pickLabel, Res.drawable.symbol_unfold_more, onPick)
        HeaderButton("Settings", Res.drawable.symbol_settings, onSettings)
    }
}

@Composable
private fun HeaderButton(
    description: String,
    icon: DrawableResource,
    onClick: () -> Unit,
) = IconButton(description, onClick, look = IconButtonLook.Bare) {
    CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
        Symbol(icon, size = SidebarTokens.iconSize)
    }
}

@Composable
private fun HeaderTitle(
    title: String,
    subtitle: String?,
    avatars: List<ChipAvatar>,
    pickLabel: String,
    onPick: (() -> Unit)?,
    modifier: Modifier,
) {
    Row(
        modifier
            .fillMaxHeight()
            .padding(vertical = PanelTokens.headerContentPadding)
            .pickButton(pickLabel, onPick)
            .padding(horizontal = SidebarTokens.entryPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SidebarTokens.headerGap),
    ) { ScopeTitle(title, subtitle, avatars) }
}

/** Makes the title a button that opens the picker, unless there is nothing to pick. */
@Composable
private fun Modifier.pickButton(
    pickLabel: String,
    onPick: (() -> Unit)?,
): Modifier {
    if (onPick == null) return this
    val interactions = remember { MutableInteractionSource() }
    val shape = SmoothCornerShape(SidebarTokens.entryRadius)
    return clickable(interactions, indication = null, onClickLabel = pickLabel, role = Role.Button, onClick = onPick)
        .clip(shape)
        .controlPressFeedback(interactions, shape)
}

@Composable
private fun RowScope.ScopeTitle(
    title: String,
    subtitle: String?,
    avatars: List<ChipAvatar>,
) {
    if (avatars.isNotEmpty()) {
        SilentAvatarStack(
            avatars,
            PanelTokens.stackAvatarSize,
            overlap = PanelTokens.stackAvatarOverlap,
        )
    }
    Column(Modifier.weight(1f)) {
        FadingText(
            title,
            Modifier.semantics { heading() },
            Color.Unspecified,
            TextUnit.Unspecified,
            FontWeight.SemiBold,
        )
        if (subtitle != null) SidebarDetail(subtitle)
    }
}
