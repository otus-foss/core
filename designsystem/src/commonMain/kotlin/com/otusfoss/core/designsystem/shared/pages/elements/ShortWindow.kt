package com.otusfoss.core.designsystem.shared.pages.elements

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/**
 * Whether the window is too short for tall parts that stay in place, as on a phone held sideways.
 * They belong in the part of the page that scrolls then.
 */
@Composable
public fun isShortWindow(): Boolean =
    LocalWindowInfo.current.containerSize.height < with(LocalDensity.current) { PageTokens.shortWindow.roundToPx() }
