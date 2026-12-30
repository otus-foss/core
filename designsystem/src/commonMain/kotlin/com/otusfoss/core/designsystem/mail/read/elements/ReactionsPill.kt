package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.ChipFrame
import com.otusfoss.core.designsystem.shared.controls.elements.ChipFrameStyle
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The emoji people reacted to a message with, in a pill beside its date: the [emoji], then a short
 * [label], such as the one person's name or how many reacted. Screen readers read [description],
 * such as "Ada and Grace reacted with 👍", as its name. Like the date, a tap runs [onClick].
 */
@Composable
public fun ReactionsPill(
    emoji: List<String>,
    label: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChipFrame(
        onClick,
        modifier.semantics { contentDescription = description },
        selected = null,
        enabled = true,
        style = ChipFrameStyle(OtusColors.bgDark),
    ) {
        Text(
            "${emoji.joinToString("")} $label",
            style = panelTextStyle(),
            color = OtusColors.text2,
            maxLines = 1,
            softWrap = false,
        )
    }
}
