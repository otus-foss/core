package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

/**
 * Whether the content sits on `selectedFill`, such as inside a selected card or chip. Quiet outlines,
 * switch tracks, and avatars are drawn in that same grey, so there they take a color that shows.
 */
public val LocalOnSelectedFill: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }

/**
 * Whether the content sits on a `bgDark` surface, such as a sheet, a dialog, or a raised card, and not
 * on the page. Value buttons and text fields are `bgDark` on a page, so on a surface they take `bgLight`.
 */
internal val LocalOnSurface: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }
