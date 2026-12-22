package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

/**
 * Whether the content sits on `selectedFill` or an accent, such as inside a selected or docked card.
 * Quiet outlines and switch tracks would vanish there, so they take a color that shows.
 */
public val LocalOnSelectedFill: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }
