package com.otusfoss.core.designsystem.shared.pages.elements

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/**
 * Whether the window is too short for tall parts that stay in place, as on a phone held sideways, or
 * would be once a part takes [taken] of its height. Such parts belong in the part of the page that
 * scrolls then.
 */
@Composable
public fun isShortWindow(taken: Dp = 0.dp): Boolean =
    LocalWindowInfo.current.containerSize.height <
        with(LocalDensity.current) { (PageTokens.shortWindow + taken).roundToPx() }
