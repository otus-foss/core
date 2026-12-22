package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.resources.symbol_bookmark_fill
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.resources.symbol_flag
import com.otusfoss.core.designsystem.resources.symbol_reply
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.folders.elements.FolderGlyph
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.FolderTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import org.jetbrains.compose.resources.DrawableResource

/** [line]'s icon in [iconColor], then its parts on one line, with quiet parts in text3. */
@Composable
internal fun RowLineText(
    line: RowLine,
    style: LineStyle,
    iconColor: Color,
    modifier: Modifier = Modifier,
) {
    val quiet = OtusColors.text3
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(InboxTokens.markGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        line.icon?.let { MarkSymbol(it, iconColor) }
        Text(
            buildAnnotatedString {
                line.parts.forEach { part ->
                    if (part.quiet) withStyle(SpanStyle(color = quiet)) { append(part.text) } else append(part.text)
                }
            },
            Modifier.weight(1f, fill = false),
            color = style.color,
            fontSize = style.size,
            lineHeight = style.lineHeight,
            fontWeight = style.weight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The marks, folder glyphs, and "+N" at the end of line 2. */
@Composable
internal fun RowEndIcons(
    text: CompactRowText,
    markColor: Color,
) {
    RowMarks(text.marks, markColor)
    text.folders.forEach { FolderGlyph(it.color, icon = it.icon) }
    if (text.moreFolders > 0) {
        Text(
            "+${text.moreFolders}",
            color = OtusColors.text3,
            fontSize = InboxTokens.moreFoldersSize,
            lineHeight = InboxTokens.moreFoldersSize,
            maxLines = 1,
        )
    }
}

/**
 * [marks] side by side, each [FolderTokens.markSize] wide. Plain marks take [markColor]; Flagged and
 * Read later stay text1, since they are what the user marked.
 */
@Composable
internal fun RowMarks(
    marks: List<RowMark>,
    markColor: Color,
) {
    marks.forEach { mark ->
        when (mark) {
            RowMark.Answered -> MarkSymbol(Res.drawable.symbol_reply, markColor)
            RowMark.Attachment -> MarkSymbol(Res.drawable.symbol_attach_file, markColor)
            RowMark.Invite -> MarkSymbol(Res.drawable.symbol_event, markColor)
            RowMark.Flagged -> MarkSymbol(Res.drawable.symbol_flag, OtusColors.text1)
            RowMark.ReadLater -> MarkSymbol(Res.drawable.symbol_bookmark_fill, OtusColors.text1)
        }
    }
}

@Composable
private fun MarkSymbol(
    resource: DrawableResource,
    color: Color,
) {
    CompositionLocalProvider(LocalContentColor provides color) { Symbol(resource, size = FolderTokens.markSize) }
}
