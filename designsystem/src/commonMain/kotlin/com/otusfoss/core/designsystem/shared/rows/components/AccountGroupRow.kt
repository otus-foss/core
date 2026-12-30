package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.ExpandChevron
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.SilentAvatarStack
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.FolderRowTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/**
 * Heads one account's part of a list, such as its folders: an [avatar], the account's
 * [title], an optional [action] such as a New folder button, and a chevron. Tapping it folds the
 * part away.
 */
@Composable
public fun AccountGroupRow(
    title: String,
    avatar: ChipAvatar,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = SettingTokens.rowHeight)
            .semantics { heading() }
            .toggleable(expanded, interactions, indication = null, role = Role.Button, onValueChange = onExpandedChange)
            .controlPressFeedback(interactions)
            .padding(start = PageTokens.textInset, end = FolderRowTokens.endPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FolderRowTokens.accountGap),
    ) {
        SilentAvatarStack(listOf(avatar), FolderRowTokens.accountAvatar)
        FadingText(title, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
        // The same two columns as a FolderSettingRow's settings icon and drag handle.
        TrailingIcons(first = action, last = { ExpandChevron(expanded) })
    }
}
