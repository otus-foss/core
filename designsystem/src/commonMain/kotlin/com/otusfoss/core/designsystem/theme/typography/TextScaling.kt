package com.otusfoss.core.designsystem.theme.typography

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp

/**
 * This height at the user's text size, for what holds one line of text, such as a pill. It grows
 * exactly as a line height of the same number does, and never gets smaller than itself. Android
 * enlarges small text more than large text, so multiplying by the font scale would not match.
 */
@Composable
internal fun Dp.growingWithText(): Dp = with(LocalDensity.current) { value.sp.toDp() }.coerceAtLeast(this)
