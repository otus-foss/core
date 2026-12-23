package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens

/** The short bar that says a panel or a sheet can be dragged, placed by [modifier]. */
@Composable
internal fun GrabHandle(modifier: Modifier) {
    Box(
        modifier
            .size(PanelTokens.handleWidth, PanelTokens.handleHeight)
            .clip(CircleShape)
            .background(OtusColors.text3.copy(alpha = PanelTokens.HANDLE_ALPHA)),
    )
}
