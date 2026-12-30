package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens

/**
 * The messages of a conversation, newest first, above the word in a [MailDock] that counts them: a row
 * each with the sender, the date, and one line of text. The [current] row is tinted. Tapping a row runs
 * [onSelect] with its index. The rows scroll where they do not fit.
 */
@Composable
public fun ThreadList(
    entries: List<ThreadEntry>,
    current: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScrollingColumn(modifier) {
        entries.forEachIndexed { index, entry ->
            ThreadMessageRow(
                entry,
                Modifier
                    .background(if (index == current) OtusColors.selectedFill else Color.Transparent)
                    .selectable(index == current, role = Role.Button) { onSelect(index) }
                    .heightIn(min = ReadTokens.historyRowHeight),
                inset = ReadTokens.historyInset,
                avatarSize = ReadTokens.historyAvatarSize,
                strong = true,
            )
        }
    }
}
