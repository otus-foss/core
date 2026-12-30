package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.designsystem.shared.controls.elements.NeutralButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.feedback.EmptyStateTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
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
            if (actionLabel != null) NeutralButton(actionLabel, onAction)
        }
    }
}
