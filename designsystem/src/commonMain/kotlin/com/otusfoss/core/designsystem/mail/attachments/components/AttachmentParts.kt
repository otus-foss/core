package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.mail.attachments.elements.FileIcon
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_download
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/** The [summary], such as "3 attachments · 4.2 MB", as a heading: the count in semibold, then the size in `text2`. */
@Composable
internal fun SummaryText(
    summary: String,
    modifier: Modifier = Modifier,
) {
    val count = summary.substringBefore(SUMMARY_SPLIT)
    val size = summary.substringAfter(SUMMARY_SPLIT, missingDelimiterValue = "")
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(ReadTokens.summaryGap)) {
        FadingText(count, Modifier, OtusColors.text1, ReadTokens.itemTitleSize, FontWeight.SemiBold)
        FadingText(size, Modifier.weight(1f, fill = false), OtusColors.text2, ReadTokens.itemTitleSize)
    }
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
        horizontalArrangement = Arrangement.spacedBy(ReadTokens.fileGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FileIcon(file, ReadTokens.fileTileSize)
        Column(Modifier.weight(1f)) {
            FadingText(
                file.name,
                Modifier,
                OtusColors.text1,
                ReadTokens.itemTitleSize,
                lineHeight = ReadTokens.itemTitleLineHeight,
            )
            FadingText(
                file.detail,
                Modifier,
                OtusColors.text2,
                ReadTokens.fileDetailSize,
                lineHeight = ReadTokens.fileDetailLineHeight,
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
        ) { Symbol(Res.drawable.symbol_download, size = ReadTokens.itemIconSize) }
    }
}

private const val SUMMARY_SPLIT = " · "
