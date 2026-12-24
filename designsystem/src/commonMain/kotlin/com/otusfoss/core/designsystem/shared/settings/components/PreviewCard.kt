package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.settings.PreviewTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/**
 * A raised card on a page that names a part of the app, [title] over a `text2` [description], and
 * shows it as it is, such as an action bar. The whole card is one button that opens its editor
 * with [onClick], so screen readers skip the [preview] inside it.
 */
@Composable
public fun PreviewCard(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    preview: @Composable () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val shape = SmoothCornerShape(PreviewTokens.radius)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .raisedSurface(shape)
            .clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
            .controlPressFeedback(interactions, shape)
            .padding(PreviewTokens.inset),
        verticalArrangement = Arrangement.spacedBy(PreviewTokens.gap),
    ) {
        PreviewHeader(title, description)
        Box(Modifier.clearAndSetSemantics {}) {
            preview()
            // Lies over the preview's own buttons, so a tap on one reaches the card instead.
            Box(Modifier.matchParentSize().pointerInput(Unit) {})
        }
    }
}

@Composable
private fun PreviewHeader(
    title: String,
    description: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SettingTokens.textGap)) {
            Text(title, fontSize = SettingTokens.titleSize, lineHeight = SettingTokens.titleLineHeight)
            Text(
                description,
                color = OtusColors.text2,
                fontSize = SettingTokens.descriptionSize,
                lineHeight = SettingTokens.descriptionLineHeight,
            )
        }
        Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true, size = SettingTokens.chevronSize)
    }
}
