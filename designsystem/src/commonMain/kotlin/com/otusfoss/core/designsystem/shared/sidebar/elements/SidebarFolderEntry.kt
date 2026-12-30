package com.otusfoss.core.designsystem.shared.sidebar.elements

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.LeadingSymbol
import com.otusfoss.core.designsystem.shared.rows.elements.nestIndent
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens

/**
 * A folder in the sidebar tree. With subfolders, [expanded] is non-null and an arrow at the row's
 * end shows or hides them. Tapping the row calls [onClick]; a long press calls [onLongClick], such
 * as to open the folder's actions. The icon takes
 * [LocalIconTint][com.otusfoss.core.designsystem.shared.controls.elements.LocalIconTint], such as the
 * folder's color, else text3. It fits
 * [com.otusfoss.core.designsystem.shared.rows.components.CollapsibleTree]'s row callback.
 */
@Composable
public fun SidebarFolderEntry(
    folder: SidebarFolder,
    selected: Boolean,
    expanded: Boolean?,
    onExpandedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
): Unit =
    SidebarRow(
        selected,
        onClick,
        modifier,
        onLongClick,
        // The arrow's touch target reaches the row's end.
        endInset = if (expanded == null) SidebarTokens.entryPadding else 0.dp,
    ) {
        // Untinted folders step back in text3, so colored ones stand out.
        CompositionLocalProvider(LocalContentColor provides OtusColors.text3) {
            Box(Modifier.nestIndent(SidebarTokens.nestIndent, folder.depth)) {
                LeadingSymbol(folder.icon ?: Res.drawable.symbol_folder, SidebarTokens.iconSize)
            }
        }
        FadingText(folder.label, Modifier.weight(1f), OtusColors.text1)
        if (folder.count != null || expanded != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                folder.count?.let { SidebarDetail(it) }
                expanded?.let { SidebarExpandButton(folder.label, it, onExpandedChange) }
            }
        }
    }
