package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.LocalContentColor
import androidx.compose.material.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_more_horiz
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.overlays.components.HoldMenu
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens

/**
 * A theme to pick: [sketch]'s colors as rings above [title]. A ring around the card marks the
 * selected one; the card is one radio button, so a screen reader says which one is selected.
 * With [actions], a long press opens them in a [HoldMenu] that leaves the page undimmed, and the selected
 * card shows a more button that opens them.
 */
@Composable
public fun ThemeCard(
    title: String,
    sketch: OtusPalette,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: List<UiAction> = emptyList(),
) {
    val shape = SmoothCornerShape(ThemeTokens.cardRadius)
    val interactions = remember { MutableInteractionSource() }
    HoldMenu(title, actions, modifier, dimsApp = false) { openMenu ->
        Column(
            Modifier
                .semantics { this.selected = selected }
                .combinedClickable(
                    interactions,
                    indication = null,
                    role = Role.RadioButton,
                    onLongClickLabel = openMenu?.let { "Theme actions" },
                    onLongClick = openMenu,
                    onClick = onClick,
                ).controlPressFeedback(interactions, shape)
                .background(OtusColors.bgDark, shape)
                .strokeBorder(
                    if (selected) ThemeTokens.swatchRing else Sizes.borderWidth,
                    if (selected) OtusColors.text1 else OtusColors.surfaceEdge,
                    shape,
                ).padding(ThemeTokens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ThemeTokens.cardGap),
        ) {
            ThemeRings(sketch)
            CardLabel(title, openMenu.takeIf { selected })
        }
    }
}

/** The title, then with [onMenu] the more button. */
@Composable
private fun CardLabel(
    title: String,
    onMenu: (() -> Unit)?,
) {
    Row(
        // Taller where large text needs it.
        Modifier.heightIn(min = ThemeTokens.cardTitleHeight),
        horizontalArrangement = Arrangement.spacedBy(Spacing.inlineGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FadingText(
            title,
            Modifier.weight(1f),
            LocalContentColor.current,
            ThemeTokens.cardTitleSize,
            FontWeight.SemiBold,
            ThemeTokens.cardTitleLineHeight,
            style = LocalTextStyle.current,
        )
        if (onMenu != null) MoreButton(title, onMenu)
    }
}

/** A more button no taller than the title, so the card keeps its height; its touch target overflows. */
@Composable
private fun MoreButton(
    title: String,
    onClick: () -> Unit,
) {
    Box(Modifier.size(Sizes.iconSize), contentAlignment = Alignment.Center) {
        IconButton(
            "Actions for $title",
            onClick,
            Modifier.requiredSize(Sizes.touchTarget),
            look = IconButtonLook.Plain,
        ) {
            Symbol(Res.drawable.symbol_more_horiz)
        }
    }
}
