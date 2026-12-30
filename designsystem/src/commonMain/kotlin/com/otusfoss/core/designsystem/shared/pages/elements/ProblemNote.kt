package com.otusfoss.core.designsystem.shared.pages.elements

import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.theme.colors.problemColor
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/**
 * Why something on a page did not work, such as a sign-in the server refused, aligned with the text
 * inside full-width rows. Screen readers hear it when it appears.
 */
@Composable
public fun ProblemNote(text: String) {
    Text(
        text,
        Modifier
            .padding(horizontal = PageTokens.textInset)
            .semantics { liveRegion = LiveRegionMode.Polite },
        color = problemColor,
        fontSize = SettingTokens.descriptionSize,
        lineHeight = SettingTokens.descriptionLineHeight,
    )
}
