package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface

/**
 * What lies on the control panel, so its controls take the color that shows there. The pills across
 * the panel's edge are cut out of it and stay outside.
 */
@Composable
internal fun OnPanel(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalOnSurface provides true, content = content)
}
