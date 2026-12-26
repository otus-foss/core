package com.otusfoss.core.designsystem.shared.brand.elements

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.brand.BrandTokens
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** An app icon's [foreground] on its [tile], in a rounded square as most launchers show it. */
@Composable
internal fun AppIconTile(
    foreground: DrawableResource,
    tile: Brush,
    modifier: Modifier,
    size: Dp,
) {
    Box(
        modifier
            .size(size)
            .clip(SmoothCornerShape(size * (BrandTokens.appIconRadius / BrandTokens.appIconSize)))
            .background(tile),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(foreground),
            contentDescription = null,
            modifier = Modifier.requiredSize(size * BrandTokens.ADAPTIVE_ICON_BLEED),
        )
    }
}
