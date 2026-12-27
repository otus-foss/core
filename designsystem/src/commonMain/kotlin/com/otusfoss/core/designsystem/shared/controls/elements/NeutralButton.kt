package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The button of a row, a banner, or an empty page, such as Unsubscribe or Try again: a SemiBold
 * [label] on a `bgLight` pill [height] tall. A lower one keeps a 48 dp touch target.
 */
@Composable
internal fun NeutralButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = Sizes.touchTarget,
    enabled: Boolean = true,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier
            .sizeIn(minWidth = Sizes.touchTarget, minHeight = Sizes.touchTarget)
            .clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .controlPressFeedback(interactions)
                .background(OtusColors.bgLight, CircleShape)
                .heightIn(min = height)
                .padding(horizontal = ControlTokens.neutralInset),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label,
                color = if (enabled) OtusColors.text1 else OtusColors.text3,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                style = panelTextStyle(),
            )
        }
    }
}
