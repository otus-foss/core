package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.MailDetailsTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/** A muted [label], then [content] after it on lines at least [height] tall, which wrap under the label. */
@Composable
internal fun LabeledFlow(
    label: String,
    height: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(MailDetailsTokens.gap),
        verticalArrangement = Arrangement.spacedBy(MailDetailsTokens.gap),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.heightIn(min = height), contentAlignment = Alignment.Center) {
            Text(
                label,
                style = panelTextStyle(),
                color = OtusColors.text3,
                fontSize = MailDetailsTokens.labelSize,
                maxLines = 1,
            )
        }
        content()
    }
}
