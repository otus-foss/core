package com.otusfoss.core.designsystem.theme

import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.otusfoss.core.designsystem.theme.colors.OtusColors

/** Draws the text and symbols of [content] in `onAccent`, for what sits on an `accentDark` fill. */
@Composable
internal fun OnAccent(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides OtusColors.onAccent, content = content)
}
