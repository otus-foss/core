package com.otusfoss.core.designsystem.shared.settings.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.readableOn
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.wholeLine
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle

/**
 * The current value of a setting in a filled chip, such as a choice or the word "Edit"; a
 * [value] that does not fit fades out. A [swatch] puts a dot of that color before it, such as the
 * current accent. A [fill] colors the whole chip, such as a color shown by its hex code, and the
 * text takes whichever of `text1` and `bgDark` reads better on it. It only shows the value; the
 * enclosing row acts and supplies the accessible name.
 */
@Composable
public fun ValueButton(
    value: String,
    modifier: Modifier = Modifier,
    swatch: Color? = null,
    fill: Color? = null,
) {
    ValueFrame(modifier.widthIn(max = SettingTokens.valueMaxWidth), swatch, fill) {
        val color = fill?.let(::readableOn) ?: Color.Unspecified
        FadingText(
            value,
            Modifier.weight(1f, fill = false),
            color,
            TextUnit.Unspecified,
            style = LocalTextStyle.current.wholeLine(SettingTokens.titleLineHeight),
        )
    }
}

/**
 * A [ValueButton] that is a button of its own, for where no row acts for it, such as the start
 * time in a form. It takes the width its [value] needs and fades a value that has less. Screen
 * readers hear [description], which also says what the value is, such as "Start time, 17:00".
 */
@Composable
public fun ValueButton(
    value: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier
            .sizeIn(minWidth = Sizes.touchTarget, minHeight = Sizes.touchTarget)
            .clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        val shape = SmoothCornerShape(SettingTokens.valueRadius)
        ValueFrame(Modifier.controlPressFeedback(interactions, shape), null, null) {
            FadingText(
                value,
                Modifier.weight(1f, fill = false),
                style = wholeLineStyle(TypeScale.body, SettingTokens.titleLineHeight),
            )
        }
    }
}

/** The filled chip of a [ValueButton], with its swatch before [content]. */
@Composable
private fun ValueFrame(
    modifier: Modifier,
    swatch: Color?,
    fill: Color?,
    content: @Composable RowScope.() -> Unit,
) {
    val shape = SmoothCornerShape(SettingTokens.valueRadius)
    Row(
        modifier
            .then(if (fill == null) Modifier.controlSurface(shape) else Modifier.colorChip(fill, shape))
            .padding(
                start = if (swatch == null) SettingTokens.valuePaddingHorizontal else SettingTokens.valuePaddingSwatch,
                end = SettingTokens.valuePaddingHorizontal,
                top = SettingTokens.valuePaddingVertical,
                bottom = SettingTokens.valuePaddingVertical,
            ),
        horizontalArrangement = Arrangement.spacedBy(SettingTokens.valueSwatchGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (swatch != null) {
            Box(
                Modifier
                    .size(ThemeTokens.valueDot)
                    .background(swatch, CircleShape)
                    .border(Sizes.borderWidth, OtusColors.text2, CircleShape),
            )
        }
        content()
    }
}

/** [fill] in [shape] with an outline, since the color may be the page's own. */
private fun Modifier.colorChip(
    fill: Color,
    shape: Shape,
): Modifier = background(fill, shape).strokeBorder(Sizes.borderWidth, OtusColors.bgLight, shape)
