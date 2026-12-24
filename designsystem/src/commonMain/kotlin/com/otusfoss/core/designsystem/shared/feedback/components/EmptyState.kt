package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.feedback.EmptyStateTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * What a page says when it has nothing to list, with an optional action, a little above its middle. It
 * scrolls when its height is bounded; inside a page that already scrolls, it takes its own height and
 * the page scrolls it.
 */
@Composable
public fun EmptyState(
    title: String,
    description: String?,
    icon: DrawableResource,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    BoxWithConstraints(
        Modifier.fillMaxSize().padding(EmptyStateTokens.inset),
        contentAlignment = BiasAlignment(horizontalBias = 0f, verticalBias = PageTokens.CENTER_BIAS),
    ) {
        Column(
            (if (constraints.hasBoundedHeight) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .widthIn(max = EmptyStateTokens.maxWidth),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EmptyStateTokens.itemGap),
        ) {
            Symbol(icon, size = EmptyStateTokens.iconSize)
            Text(
                title,
                fontSize = TypeScale.title,
                lineHeight = TypeScale.titleLineHeight,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            if (description != null) {
                Text(
                    description,
                    color = OtusColors.text2,
                    fontSize = TypeScale.label,
                    lineHeight = EmptyStateTokens.descriptionLineHeight,
                    textAlign = TextAlign.Center,
                )
            }
            if (actionLabel != null) EmptyStateButton(actionLabel, onAction)
        }
    }
}

@Composable
private fun EmptyStateButton(
    label: String,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        Modifier
            .clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
            .controlPressFeedback(interactions)
            .controlSurface(CircleShape)
            .heightIn(min = Sizes.touchTarget)
            .padding(horizontal = EmptyStateTokens.buttonInset),
        contentAlignment = Alignment.Center,
    ) { Text(label, style = panelTextStyle(), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center) }
}
