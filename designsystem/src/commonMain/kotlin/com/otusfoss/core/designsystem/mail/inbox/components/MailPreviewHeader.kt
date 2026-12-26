package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.otusfoss.core.designsystem.shared.controls.elements.fadeBottom
import com.otusfoss.core.designsystem.shared.rows.components.EntryDetail
import com.otusfoss.core.designsystem.shared.rows.components.EntryLines
import com.otusfoss.core.designsystem.shared.rows.components.entryDetailStyle
import com.otusfoss.core.designsystem.shared.rows.components.entryTitleStyle
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens

/**
 * The top of a mail's preview card: its [subject] and [date], then its [sender], beside the
 * [avatar], an [EntryTokens.avatarSize] one. The insets and type are those of a [CompactContentRow],
 * so the row a preview grows out of lines up with it.
 */
@Composable
public fun MailPreviewHeader(
    subject: String,
    sender: String,
    date: String,
    avatar: @Composable () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(EntryTokens.paddingHorizontal, EntryTokens.paddingVertical),
        horizontalArrangement = Arrangement.spacedBy(EntryTokens.contentGap),
    ) {
        avatar()
        EntryLines(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(InboxTokens.endGap)) {
                Subject(subject, Modifier.weight(1f).alignByBaseline())
                Text(
                    date,
                    Modifier.alignByBaseline(),
                    color = OtusColors.text2,
                    maxLines = 1,
                    style = entryDetailStyle(),
                )
            }
            EntryDetail(sender)
        }
    }
}

/** The [subject] on as many lines as it needs up to [SUBJECT_LINES], where the last one fades out. */
@Composable
private fun Subject(
    subject: String,
    modifier: Modifier,
) {
    var clipped by remember(subject) { mutableStateOf(false) }
    Text(
        subject,
        if (clipped) modifier.fadeBottom() else modifier,
        color = OtusColors.text1,
        fontWeight = FontWeight.SemiBold,
        maxLines = SUBJECT_LINES,
        overflow = TextOverflow.Clip,
        onTextLayout = { clipped = it.hasVisualOverflow },
        style = entryTitleStyle(),
    )
}

/** The most lines a subject takes, so a long one leaves room for the body. */
private const val SUBJECT_LINES = 3
