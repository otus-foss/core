package com.otusfoss.core.designsystem.shared.sidebar.elements

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens

/** A quiet `text3` caption over a group of sidebar rows, such as an account's name over its calendars. */
@Composable
public fun SidebarCaption(
    text: String,
    modifier: Modifier = Modifier,
) {
    FadingText(
        text,
        modifier
            .fillMaxWidth()
            .padding(horizontal = SidebarTokens.entryPadding)
            .padding(top = SidebarTokens.captionTop, bottom = SidebarTokens.captionBottom)
            .semantics { heading() },
        OtusColors.text3,
        SidebarTokens.detailSize,
        lineHeight = SidebarTokens.detailLineHeight,
    )
}
