package com.otusfoss.core.designsystem.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors

/** A [surface], a page's by default, [width] wide, for pictures of parts that sit on it. */
@Composable
internal fun OnPage(
    width: Dp = 344.dp,
    textScale: Float = 1f,
    surface: Color = OtusColors.bgRegular,
    direction: LayoutDirection = LayoutDirection.Ltr,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current.density
    CompositionLocalProvider(
        LocalDensity provides Density(density, textScale),
        LocalLayoutDirection provides direction,
        LocalOnSurface provides (surface != OtusColors.bgRegular),
    ) {
        Column(
            Modifier.width(width).background(surface).padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}
