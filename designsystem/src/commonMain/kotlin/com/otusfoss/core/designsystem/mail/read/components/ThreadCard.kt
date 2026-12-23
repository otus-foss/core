package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_forum
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens

/**
 * The messages of a conversation, newest first, on a card grown over the page: its [title], such as
 * "6 messages", then a row each with the sender, the date, and one line of text. The [current] row is
 * tinted. [progress] is how far the card has grown. Tapping a row runs [onSelect] with its index, and
 * tapping the title [onFold]. The rows scroll where they do not fit.
 */
@Composable
public fun ThreadCard(
    title: String,
    entries: List<ThreadEntry>,
    current: Int,
    progress: () -> Float,
    onSelect: (Int) -> Unit,
    onFold: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GrownCard(
        progress,
        modifier,
        top = { MailCardHeading(Res.drawable.symbol_forum, title, "Hide the messages", onFold) },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = ReadTokens.historyBottom),
        ) {
            entries.forEachIndexed { index, entry ->
                ThreadMessageRow(
                    entry,
                    Modifier
                        .background(if (index == current) OtusColors.selectedFill else Color.Transparent)
                        .selectable(index == current, role = Role.Button) { onSelect(index) }
                        .heightIn(min = ReadTokens.historyRowHeight)
                        .padding(horizontal = ReadTokens.historyInset),
                    ReadTokens.historyAvatarSize,
                    strong = true,
                )
            }
        }
    }
}
