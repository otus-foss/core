package com.otusfoss.core.designsystem.calendar.brand.elements

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.brand_calendar_icon
import com.otusfoss.core.designsystem.shared.brand.elements.AppIconTile
import com.otusfoss.core.designsystem.theme.brand.BrandColors
import com.otusfoss.core.designsystem.theme.brand.BrandTokens

/** Calendar's app icon: the owl behind a calendar page, in a rounded square. */
@Composable
public fun CalendarAppIcon(
    modifier: Modifier = Modifier,
    size: Dp = BrandTokens.appIconSize,
) {
    AppIconTile(Res.drawable.brand_calendar_icon, SolidColor(BrandColors.iconBackground), modifier, size)
}
