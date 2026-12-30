package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.selection.RuleChipTokens

/**
 * A group of conditions inside a rule, such as "any of these senders": an outline around
 * [content], usually its all-or-any switch, its [RuleChip]s, and a chip that adds one. Its corners
 * follow the chips' inside it.
 */
@Composable
public fun RuleGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .strokeBorder(Sizes.borderWidth, OtusColors.bgLight, SmoothCornerShape(RuleChipTokens.groupRadius))
            .padding(RuleChipTokens.groupInset),
        verticalArrangement = Arrangement.spacedBy(RuleChipTokens.groupInset),
        content = content,
    )
}
