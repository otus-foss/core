package com.otusfoss.core.designsystem.mail.sidebar.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.LeadingSymbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * What a tile of a [SidebarTileEditor][com.otusfoss.core.designsystem.mail.sidebar.components.SidebarTileEditor]
 * shows: [icon] over [label].
 */
@Composable
public fun PinnedTile(
    label: String,
    icon: DrawableResource,
) {
    Column(
        Modifier.padding(SidebarTokens.editorTilePadding),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        LeadingSymbol(icon, SidebarTokens.iconSize)
        FadingText(label, Modifier, OtusColors.text1, fontWeight = FontWeight.SemiBold)
    }
}
