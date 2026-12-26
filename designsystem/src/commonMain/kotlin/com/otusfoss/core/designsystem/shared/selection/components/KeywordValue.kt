package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.people.PersonPillTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/** A semibold [value] after the [keyword] that says what it is, such as "From" before an address. */
@Composable
internal fun KeywordValue(
    keyword: String,
    value: String,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(PersonPillTokens.gap)) {
        Keyword(keyword)
        FadingText(
            value,
            Modifier.weight(1f, fill = false),
            fontSize = SettingTokens.titleSize,
            fontWeight = FontWeight.SemiBold,
            lineHeight = SettingTokens.titleLineHeight,
            style = LocalTextStyle.current,
        )
    }
}

/** The word before a value, in `text2` unless [color] dims it further. */
@Composable
internal fun Keyword(
    text: String,
    color: Color = OtusColors.text2,
) = Text(
    text,
    color = color,
    fontSize = SettingTokens.titleSize,
    lineHeight = SettingTokens.titleLineHeight,
    maxLines = 1,
)
