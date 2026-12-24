package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.components.StripChevron
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.MailDetailsTokens
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * Other mail that belongs with the open message, such as more from its sender, as a section that
 * sits straight on a panel: a header with the [title] that runs [onToggle], and, while [open], one
 * row per mail. An unread mail's subject is semibold. Tapping a row runs [onOpen] with its index.
 */
@Composable
public fun MoreMail(
    title: String,
    lines: List<MailLine>,
    open: Boolean,
    onToggle: () -> Unit,
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = ReadTokens.lineHeight)
                .clickable(onClickLabel = if (open) "Fold" else "Unfold", role = Role.Button, onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FadingText(
                title,
                Modifier.weight(1f),
                OtusColors.text1,
                MailDetailsTokens.textSize,
                FontWeight.SemiBold,
            )
            StripChevron(up = open)
        }
        if (open) lines.forEachIndexed { index, line -> MailLineRow(line) { onOpen(index) } }
    }
}

@Composable
private fun MailLineRow(
    line: MailLine,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = MailDetailsTokens.mailHeight)
            .clickable(role = Role.Button, onClick = onClick),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(StripTokens.gap)) {
            FadingText(
                line.subject,
                Modifier.weight(1f).alignByBaseline(),
                OtusColors.text1,
                MailDetailsTokens.textSize,
                if (line.unread) FontWeight.SemiBold else FontWeight.Normal,
                lineHeight = MailDetailsTokens.textLineHeight,
            )
            Text(
                line.date,
                Modifier.alignByBaseline(),
                style = panelTextStyle(),
                color = OtusColors.text2,
                fontSize = MailDetailsTokens.labelSize,
                maxLines = 1,
            )
        }
        FadingText(line.preview, Modifier, OtusColors.text2, MailDetailsTokens.labelSize)
    }
}
