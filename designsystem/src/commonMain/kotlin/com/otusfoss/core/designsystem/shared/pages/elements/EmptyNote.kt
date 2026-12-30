package com.otusfoss.core.designsystem.shared.pages.elements

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/**
 * What a page with nothing to list says when a line is enough, such as "No matching settings". It
 * stands in the middle of the page, near the top, so the keyboard leaves it in view.
 */
@Composable
public fun EmptyNote(text: String) {
    Text(
        text,
        Modifier
            .fillMaxWidth()
            .padding(top = PageTokens.emptyNoteTop)
            .padding(horizontal = PageTokens.emptyNoteInset),
        color = OtusColors.text2,
        textAlign = TextAlign.Center,
    )
}
