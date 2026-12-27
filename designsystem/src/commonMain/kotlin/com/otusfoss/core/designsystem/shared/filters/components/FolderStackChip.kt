package com.otusfoss.core.designsystem.shared.filters.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.Chip
import com.otusfoss.core.designsystem.shared.controls.elements.ChipLabel
import com.otusfoss.core.designsystem.shared.controls.elements.ChipRole
import com.otusfoss.core.designsystem.shared.controls.elements.ChipText
import com.otusfoss.core.designsystem.shared.controls.elements.annotated
import com.otusfoss.core.designsystem.shared.folders.elements.FolderGlyph
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.selection.FilterTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A selected pill for chosen folders: up to [FilterTokens.FOLDER_STACK_LIMIT] overlapping
 * [folders], the first folder's [label] with its prefix, such as "Freelancing / Invoices",
 * and an optional, smaller [more] count, such as "+2". Screen readers hear [description].
 */
@Composable
public fun FolderStackChip(
    folders: List<StackedFolder>,
    label: ChipLabel,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    more: String? = null,
) {
    Chip(
        label = null,
        onClick,
        modifier.semantics { contentDescription = description },
        selected = true,
        role = ChipRole.Button,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(-FilterTokens.folderStackOverlap)) {
                folders.take(FilterTokens.FOLDER_STACK_LIMIT).forEach {
                    FolderGlyph(it.color, icon = it.icon, size = Sizes.iconSize)
                }
            }
            ChipText(label.annotated())
            if (more != null) {
                Text(more, style = panelTextStyle(), color = OtusColors.onAccent, fontSize = TypeScale.label)
            }
        }
    }
}
