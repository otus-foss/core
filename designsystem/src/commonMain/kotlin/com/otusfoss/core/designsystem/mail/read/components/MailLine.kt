package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.MailDetailsTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * One mail in a short list, such as [MoreMail]'s: its [subject], the start of its text if the list
 * shows that, its [date], and whether it is [unread].
 */
public class MailLine(
    public val subject: String,
    public val preview: String?,
    public val date: String,
    public val unread: Boolean = false,
)

/**
 * A [line] of mail that runs [onClick], its date at the end. An unread mail's subject is semibold.
 * The touch target reaches [inset] past the text at both sides.
 */
@Composable
public fun MailLineRow(
    line: MailLine,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inset: Dp = 0.dp,
) {
    val height = if (line.preview == null) MailDetailsTokens.plainMailHeight else MailDetailsTokens.mailHeight
    Column(
        modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            // The semibold subject says it to the eye only.
            .semantics { if (line.unread) stateDescription = "Unread" }
            .heightIn(min = height)
            .padding(horizontal = inset),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(MailDetailsTokens.mailGap)) {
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
        if (line.preview != null) FadingText(line.preview, Modifier, OtusColors.text2, MailDetailsTokens.labelSize)
    }
}
