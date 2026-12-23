package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens

/**
 * The messages of a conversation, newest first, a row each with the sender, the date and one line of
 * text. The [current] row is tinted and its name semibold; tapping a row runs [onSelect] with its
 * index. The rows scroll where they do not fit.
 */
@Composable
public fun ThreadList(
    entries: List<ThreadEntry>,
    current: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        entries.forEachIndexed { index, entry ->
            ThreadMessageRow(
                entry,
                Modifier
                    .background(if (index == current) OtusColors.bgRegular else Color.Transparent)
                    .selectable(index == current, role = Role.Button) { onSelect(index) }
                    .heightIn(min = ReadTokens.historyRowHeight),
                current = index == current,
            )
        }
    }
}
