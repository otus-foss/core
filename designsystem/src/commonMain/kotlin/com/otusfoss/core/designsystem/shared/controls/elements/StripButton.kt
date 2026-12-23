package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * The outlined button at the end of a strip or banner, such as Unsubscribe or Show: a `bgRegular`
 * pill [height] tall with a `bgLight` border, an optional [icon], and a semibold label. It keeps a
 * 48 dp touch target. [maxLabelWidth] reserves space for the strip's text unless the button
 * can move to a line of its own.
 * [minWidth] keeps the pill one size while its label changes, with the label centered. On a card
 * it is not [outlined] but filled with `bgLight`, and takes a little more room around its label.
 */
@Composable
internal fun StripButton(
    label: String,
    icon: DrawableResource?,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = 0.dp,
    maxLabelWidth: Dp = StripTokens.buttonLabelMaxWidth,
    outlined: Boolean = true,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier
            .sizeIn(minWidth = Sizes.touchTarget, minHeight = Sizes.touchTarget)
            .clickable(interactions, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            Modifier.controlPressFeedback(interactions),
            shape = CircleShape,
            color = if (outlined) OtusColors.bgRegular else OtusColors.bgLight,
            contentColor = OtusColors.text1,
            border = if (outlined) BorderStroke(Sizes.borderWidth, OtusColors.bgLight) else null,
        ) {
            Row(
                Modifier
                    .heightIn(min = height)
                    .widthIn(min = minWidth)
                    .padding(horizontal = if (outlined) StripTokens.buttonPadding else StripTokens.plainButtonPadding),
                horizontalArrangement = Arrangement.spacedBy(StripTokens.glyphGap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) Symbol(icon, size = StripTokens.buttonIconSize)
                Text(
                    label,
                    Modifier.widthIn(max = maxLabelWidth),
                    style = panelTextStyle(),
                    fontSize = StripTokens.buttonTextSize,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
