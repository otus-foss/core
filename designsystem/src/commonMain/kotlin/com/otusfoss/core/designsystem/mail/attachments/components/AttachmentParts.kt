package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.mail.attachments.elements.FileIcon
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_download
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.rows.components.topHairline
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/** The summary, such as "3 attachments · 4.2 MB", with the part after the first dot in `text3`. */
@Composable
internal fun SummaryText(
    summary: String,
    fontSize: TextUnit,
    bold: Boolean,
    modifier: Modifier = Modifier,
) {
    val head = summary.substringBefore(SUMMARY_SPLIT)
    val tail = summary.removePrefix(head)
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal)) { append(head) }
            withStyle(SpanStyle(color = OtusColors.text3)) { append(tail) }
        },
        modifier,
        style = panelTextStyle(),
        fontSize = fontSize,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** [file] as a picture: its thumbnail, else its kind's detailed page symbol with its type on it. */
@Composable
internal fun FileIcon(
    file: AttachmentFile,
    size: Dp,
) {
    FileIcon(file.kind.detailedIcon, file.label, size, picture = file.thumbnail)
}

/**
 * One file in a list: tapping it runs [onOpen]; its download button runs [onSave]. The row's
 * content sits [contentPadding] in from its sides.
 */
@Composable
internal fun FileRow(
    file: AttachmentFile,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = ReadTokens.fileRowHeight)
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(StripTokens.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FileIcon(file, ReadTokens.fileTileSize)
        Column(Modifier.weight(1f)) {
            Text(
                file.name,
                style = panelTextStyle(),
                fontSize = StripTokens.titleSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                file.detail,
                style = panelTextStyle(),
                color = OtusColors.text3,
                fontSize = ReadTokens.detailSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // The default ripple, as on Save all, also shows a quick tap inside the scrolling file list.
        Box(
            Modifier
                .size(Sizes.touchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onSave)
                .semantics { contentDescription = "Save ${file.name}" },
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                Symbol(Res.drawable.symbol_download)
            }
        }
    }
}

private const val SUMMARY_SPLIT = " · "
