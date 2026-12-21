package com.otusfoss.core.designsystem.shared.day.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens

/** The bar in a calendar's [color] before what belongs to it. The caller sets its height. */
@Composable
internal fun ColorBar(
    color: FolderColor,
    modifier: Modifier,
) {
    Box(modifier.width(DayTokens.barWidth).background(color.solid, CircleShape))
}

/** The calendar's color, or `text2` for a calendar without one. */
internal val FolderColor.solid: Color
    get() = tint ?: OtusColors.text2
