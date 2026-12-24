package com.otusfoss.core.designsystem.shared.rows.elements

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.CaptionTokens

/** A `text2` caption over a few rows, such as a person's recent mail. */
@Composable
public fun RowCaption(
    text: String,
    modifier: Modifier = Modifier,
) {
    FadingText(
        text,
        modifier
            .fillMaxWidth()
            .padding(horizontal = PageTokens.textInset)
            .padding(top = CaptionTokens.sectionTop, bottom = CaptionTokens.sectionBottom)
            .semantics { heading() },
        OtusColors.text2,
        PageTokens.captionSize,
        lineHeight = CaptionTokens.lineHeight,
    )
}
