package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.LeadingSymbol
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.SmallAvatar
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.people.SummaryTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * A [value], such as an address, a name, or a subject word, in an outlined box. An optional
 * [keyword] before it says what the value is, such as "From" or "Subject", and an optional
 * [avatar] shows the person or company it names, or an [icon] what kind of value it is. Long
 * values fade out. It only shows the value; [ValuePicker] lets the user change it.
 */
@Composable
internal fun ValueToken(
    value: String,
    modifier: Modifier = Modifier,
    keyword: String? = null,
    avatar: ChipAvatar? = null,
    icon: DrawableResource? = null,
) {
    ValueOutline(modifier) { ValueLabel(value, keyword, avatar, icon) }
}

/** The outlined box of a [ValueToken] or [ValuePicker]. */
@Composable
internal fun ValueOutline(
    modifier: Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier
            .valueOutline(SmoothCornerShape(SettingTokens.valueRadius))
            .padding(horizontal = SettingTokens.valuePaddingHorizontal, vertical = SettingTokens.valuePaddingVertical),
        horizontalArrangement = Arrangement.spacedBy(SummaryTokens.avatarGap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * The `bgLight` stroke around a [ValueToken], a [ValuePicker], or a rule chip.
 */
internal fun Modifier.valueOutline(shape: Shape): Modifier = strokeBorder(Sizes.borderWidth, OtusColors.bgLight, shape)

/**
 * The keyword, avatar or icon, and value inside a [ValueOutline]. A disabled label dims its
 * keyword. A [fill] label's value takes the outline's spare width.
 */
@Composable
internal fun RowScope.ValueLabel(
    value: String,
    keyword: String?,
    avatar: ChipAvatar?,
    icon: DrawableResource?,
    enabled: Boolean = true,
    fill: Boolean = false,
) {
    if (keyword != null) {
        Text(
            keyword,
            color = if (enabled) OtusColors.text2 else OtusColors.text3,
            fontSize = SettingTokens.descriptionSize,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
    if (avatar != null) SmallAvatar(avatar)
    if (icon != null) LeadingSymbol(icon, SummaryTokens.avatarSize, enabled)
    FadingText(
        value,
        Modifier.weight(1f, fill = fill),
        fontSize = SettingTokens.titleSize,
        lineHeight = SettingTokens.titleLineHeight,
        style = LocalTextStyle.current,
    )
}
