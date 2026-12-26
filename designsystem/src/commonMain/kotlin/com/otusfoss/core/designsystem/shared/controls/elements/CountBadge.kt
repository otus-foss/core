package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.theme.colors.LocalOnAccent
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.LabelTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A count in an accent circle, such as the unread mail before a pill's label. A longer count, such as
 * "99+", stretches the circle into a pill, and on the accent the circle and the count swap colors. The
 * label beside it names what it counts, so it stays decorative.
 */
@Composable
public fun CountBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val onAccent = LocalOnAccent.current
    Box(
        modifier
            .defaultMinSize(LabelTokens.badgeSize, LabelTokens.badgeSize)
            .background(if (onAccent) OtusColors.onAccent else OtusColors.accentDark, CircleShape)
            .padding(horizontal = LabelTokens.badgePadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = panelTextStyle().copy(fontSize = LabelTokens.badgeTextSize, lineHeight = LabelTokens.badgeTextSize),
            color = if (onAccent) OtusColors.accentDark else OtusColors.onAccent,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}
