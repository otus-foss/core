package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.shapes.SurfaceSide
import com.otusfoss.core.designsystem.theme.shapes.openEdge
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens

/**
 * The phone's own control panel, drawn in [palette] over the page's panel as a
 * [ThemePhonePreview] grows: it fades in with the [expansion], so the page's panel turns into the
 * phone's. Give it the page panel's size. [content] sits at its bottom, such as the app's search
 * field, and is a picture like the phone's screen. A tap or drag on the panel shrinks the phone
 * like one on the phone.
 */
@Composable
public fun ThemePhonePanel(
    palette: OtusPalette,
    expansion: PhoneExpansion,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // Left out while shrunk, so it takes no taps meant for the page's panel.
    if (expansion.progress.value == 0f) return
    PhoneColors(palette) {
        Box(
            modifier
                .graphicsLayer { alpha = expansion.progress.value }
                .clearAndSetSemantics {}
                .dragsPhone(expansion)
                .clickable(remember { MutableInteractionSource() }, indication = null, onClick = expansion::collapse)
                .phoneSides(palette)
                .background(palette.bgDark, PanelTokens.bottomShape)
                .openEdge(PanelTokens.bottomShape, palette.surfaceEdge, setOf(SurfaceSide.Bottom)),
            contentAlignment = Alignment.BottomStart,
        ) {
            PhonePicture(Modifier.padding(ThemeTokens.previewPadding)) { content() }
        }
    }
}
