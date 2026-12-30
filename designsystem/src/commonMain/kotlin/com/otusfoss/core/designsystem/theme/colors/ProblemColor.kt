package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** The palette has no status colors, so a problem takes the Red folder shade of the theme. */
internal val problemColor: Color
    @Composable get() = FolderColor.Red.tint ?: OtusColors.text1
