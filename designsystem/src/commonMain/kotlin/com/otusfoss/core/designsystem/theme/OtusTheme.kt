package com.otusfoss.core.designsystem.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Colors
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.typography.AppFont
import com.otusfoss.core.designsystem.theme.typography.LocalAppFont
import com.otusfoss.core.designsystem.theme.typography.fontFamily

/** Applies [palette] to [OtusColors] and Material and draws text in [font], then lays [content] on its page color. */
@Composable
public fun OtusTheme(
    palette: OtusPalette = OtusPalette.Otus,
    font: AppFont = AppFont.System,
    content: @Composable () -> Unit,
) {
    // Set before the content composes, so the first frame already uses the new colors.
    if (OtusColors.palette != palette) OtusColors.palette = palette
    val colors = remember(palette) { palette.materialColors() }
    val family = fontFamily(font)
    val typography = remember(family) { otusTypography(family) }
    val menuDim = remember { MenuDim() }
    MaterialTheme(colors = colors, typography = typography) {
        CompositionLocalProvider(
            LocalAppFont provides font,
            LocalContentColor provides palette.text1,
            LocalContentAlpha provides 1f,
            LocalMenuDim provides menuDim,
        ) {
            Surface(
                modifier = Modifier.fillMaxSize().dimmedBy(menuDim),
                color = palette.bgRegular,
                contentColor = palette.text1,
                content = content,
            )
        }
    }
}

/** Material's typography, without the space it adds between the letters of every plain text. */
private fun otusTypography(family: FontFamily): Typography =
    Typography(defaultFontFamily = family).run { copy(body1 = body1.copy(letterSpacing = TextUnit.Unspecified)) }

private fun OtusPalette.materialColors(): Colors =
    Colors(
        primary = accentDark,
        primaryVariant = accentDark,
        secondary = accentLight,
        secondaryVariant = accentDark,
        background = bgRegular,
        surface = bgRegular,
        error = accentLight,
        onPrimary = onAccent,
        onSecondary = text1,
        onBackground = text1,
        onSurface = text1,
        onError = text1,
        isLight = isLight,
    )
