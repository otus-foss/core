package com.otusfoss.core.designsystem.shared.pages.elements

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The large heading over a part of a page, such as the day its rows are on. A
 * [PageSection][com.otusfoss.core.designsystem.shared.pages.components.PageSection] titles a small
 * group of settings instead.
 */
@Composable
public fun PageHeading(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        modifier
            .fillMaxWidth()
            .padding(horizontal = PageTokens.textInset)
            .padding(top = PageTokens.headingGap, bottom = PageTokens.rowGap)
            .semantics { heading() },
        style = panelTextStyle(),
        fontSize = TypeScale.title,
        lineHeight = TypeScale.titleLineHeight,
        fontWeight = FontWeight.SemiBold,
    )
}
