package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.material.LocalContentColor
import androidx.compose.material.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusPalette

/**
 * Gives [content] [palette]'s text color, and its controls the fill they have on a card. A page's
 * text style carries the app theme's text color, which would win over the content color, so the
 * style is replaced too.
 */
@Composable
internal fun PhoneColors(
    palette: OtusPalette,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalContentColor provides palette.text1,
        LocalOnSurface provides true,
        LocalTextStyle provides LocalTextStyle.current.copy(color = palette.text1),
        content = content,
    )
}
