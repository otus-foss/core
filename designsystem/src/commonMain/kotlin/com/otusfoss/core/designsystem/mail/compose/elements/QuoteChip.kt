package com.otusfoss.core.designsystem.mail.compose.elements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_more_horiz
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.editing.ComposeTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/**
 * The quoted message at the end of a reply or forward while it is collapsed, such as
 * "Grace Hopper wrote on 11 Oct" after a ⋯, filled like the attachment chips above it. Tapping it
 * runs [onExpand].
 */
@Composable
public fun QuoteChip(
    label: String,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = SmoothCornerShape(ComposeTokens.attachmentRadius)
    Row(
        modifier
            .padding(horizontal = PageTokens.textInset)
            .heightIn(min = Sizes.touchTarget)
            .clip(shape)
            .controlSurface(shape)
            .clickable(onClickLabel = "Show quoted text", role = Role.Button, onClick = onExpand)
            .padding(start = ComposeTokens.attachmentInset, end = Spacing.xl),
        horizontalArrangement = Arrangement.spacedBy(ComposeTokens.attachmentGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Symbol(Res.drawable.symbol_more_horiz, size = Sizes.iconSize)
        FadingText(label, Modifier)
    }
}
