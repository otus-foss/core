package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.designsystem.shared.controls.elements.ButtonPill
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.feedback.EmptyStateTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * Centered empty content with an optional action. It scrolls when its height is bounded; inside a
 * page that already scrolls, it takes its own height and the page scrolls it.
 */
@Composable
public fun EmptyState(
    title: String,
    description: String?,
    icon: DrawableResource,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(EmptyStateTokens.inset), contentAlignment = Alignment.Center) {
        Column(
            modifier = if (constraints.hasBoundedHeight) Modifier.verticalScroll(rememberScrollState()) else Modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EmptyStateTokens.itemGap),
        ) {
            Symbol(icon, size = EmptyStateTokens.iconSize)
            Text(title, fontSize = EmptyStateTokens.titleSize, textAlign = TextAlign.Center)
            if (description != null) Text(description, color = OtusColors.text2, textAlign = TextAlign.Center)
            if (actionLabel != null) ButtonPill(actionLabel, onAction, fill = OtusColors.bgLight)
        }
    }
}
