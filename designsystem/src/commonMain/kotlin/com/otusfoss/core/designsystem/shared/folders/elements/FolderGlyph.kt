package com.otusfoss.core.designsystem.shared.folders.elements

import androidx.compose.foundation.layout.Box
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.resources.symbol_folder_fill
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.SymbolTone
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.LocalOnAccent
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.FolderTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * A folder's small decorative symbol, such as on a mail row or a filter chip. A [color] other than
 * null or [FolderColor.Default] shows the folder in two opaque shades of its tint, so the color reads at full
 * strength and nothing behind it shows through. Otherwise it shows the outlined [icon] in text3, which also suits
 * system folders such as Sent, or the inbox. On the accent it takes the accent's text color, since a tint may
 * not show there.
 */
@Composable
public fun FolderGlyph(
    color: FolderColor?,
    modifier: Modifier = Modifier,
    icon: DrawableResource = Res.drawable.symbol_folder,
    size: Dp = FolderTokens.markSize,
) {
    val onAccent = LocalOnAccent.current
    val tint = color?.tint
    val symbol = if (tint != null) Res.drawable.symbol_folder_fill else icon
    Box(modifier) {
        CompositionLocalProvider(
            LocalContentColor provides if (onAccent) OtusColors.onAccent else tint ?: OtusColors.text3,
        ) {
            Symbol(symbol, size = size, tone = if (tint != null && !onAccent) SymbolTone.Shaded else SymbolTone.Duo)
        }
    }
}
