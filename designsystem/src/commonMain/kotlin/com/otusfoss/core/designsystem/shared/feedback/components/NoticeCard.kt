package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.TextAction
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.readableOn
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.feedback.NoticeTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * A card on a page that says something in a sentence or two, such as that a theme's colors are hard to
 * read, and may offer one [action] that settles it, readable even in such a theme. A long [text] wraps.
 */
@Composable
public fun NoticeCard(
    icon: DrawableResource,
    text: String,
    action: UiAction?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .raisedSurface(SmoothCornerShape(NoticeTokens.radius))
            .padding(start = NoticeTokens.inset, end = if (action == null) NoticeTokens.inset else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides OtusColors.text2) { Symbol(icon) }
        Text(
            text,
            Modifier
                .weight(1f)
                .padding(start = NoticeTokens.textStart)
                .padding(vertical = if (action == null) NoticeTokens.linePadding * 2 else NoticeTokens.linePadding),
            color = readableOn(OtusColors.bgDark),
            style = noticeText(),
        )
        if (action != null) {
            ProvideTextStyle(noticeText()) {
                TextAction(
                    action.label,
                    action.onClick,
                    NoticeTokens.actionInset,
                    color = OtusColors.readableAccent,
                    enabled = action.enabled,
                )
            }
        }
    }
}

@Composable
private fun noticeText() = panelTextStyle().copy(fontSize = TypeScale.label, lineHeight = NoticeTokens.lineHeight)
