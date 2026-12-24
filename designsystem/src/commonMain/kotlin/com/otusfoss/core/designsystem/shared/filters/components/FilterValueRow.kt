package com.otusfoss.core.designsystem.shared.filters.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.selection.FilterTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * A row that opens a filter page or list, such as Folders: an [icon], the [title], the current
 * [value] at the end, and a chevron. Screen readers hear the title, the [spokenValue], such as
 * "Clients and 4 more" for "Clients +4", and "opens page".
 */
@Composable
public fun FilterValueRow(
    icon: DrawableResource,
    title: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    spokenValue: String = value,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(FilterTokens.valueRowHeight)
            .clearAndSetSemantics {
                contentDescription = "$title, $spokenValue, opens page"
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }.clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(FilterTokens.valueRowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Symbol(icon, size = FilterTokens.valueIconSize)
        Text(title, style = panelTextStyle(), maxLines = 1)
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            FadingText(value, Modifier, OtusColors.text2, TypeScale.label)
        }
        CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
            Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true, size = FilterTokens.chevronSize)
        }
    }
}
