package com.otusfoss.core.designsystem.shared.pages.elements

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.ownDirection
import com.otusfoss.core.designsystem.theme.tokens.content.DocumentTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/** What a long text on a page, such as a license, opens with in the middle: its name, or who wrote it. */
@Composable
public fun DocumentTitle(text: String) {
    Text(
        text,
        Modifier.fillMaxWidth().documentInset().padding(top = DocumentTokens.paragraphGap),
        textAlign = TextAlign.Center,
        style = LocalTextStyle.current.ownDirection(),
    )
}

/** The heading over a part of a long text. */
@Composable
public fun DocumentHeading(text: String) {
    Text(
        text,
        Modifier
            .fillMaxWidth()
            .documentInset()
            .padding(top = DocumentTokens.headingGap)
            .semantics { heading() },
        fontWeight = FontWeight.SemiBold,
        style = LocalTextStyle.current.ownDirection(),
    )
}

/** A paragraph of a long text, or with [indented] a point of a list in it. */
@Composable
public fun DocumentParagraph(
    text: String,
    indented: Boolean = false,
) {
    Text(
        text,
        Modifier
            .fillMaxWidth()
            .documentInset()
            .padding(top = DocumentTokens.paragraphGap, start = if (indented) Spacing.indent else 0.dp),
        fontSize = SettingTokens.descriptionSize,
        lineHeight = SettingTokens.descriptionLineHeight,
        style = LocalTextStyle.current.ownDirection(),
    )
}

private fun Modifier.documentInset() = padding(horizontal = PageTokens.textInset)
