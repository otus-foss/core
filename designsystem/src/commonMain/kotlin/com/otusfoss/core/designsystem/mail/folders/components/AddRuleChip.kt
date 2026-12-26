package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.selection.RuleChipTokens

/** Adds a rule under a list of [RuleSummary] cards: a plus, then [label], on a surface as wide as they are. */
@Composable
public fun AddRuleChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
            .controlPressFeedback(interactions, CircleShape)
            .raisedSurface(CircleShape)
            .heightIn(min = Sizes.touchTarget)
            .padding(horizontal = RuleChipTokens.cardPadding),
        horizontalArrangement = Arrangement.spacedBy(RuleChipTokens.addIconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Symbol(Res.drawable.symbol_add)
        FadingText(label, Modifier)
    }
}
