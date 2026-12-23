package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.mail.inbox.elements.MailboxQuickUse
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.folders.elements.FolderGlyph
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.FolderTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import org.jetbrains.compose.resources.DrawableResource

/** [line]'s icon in [iconColor], then its [text], which gets the modifier that lets it shrink. */
@Composable
internal fun RowLineText(
    line: RowLine,
    iconColor: Color,
    modifier: Modifier = Modifier,
    text: @Composable (Modifier) -> Unit,
) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(InboxTokens.markGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        line.icon?.let { MarkSymbol(it, iconColor) }
        text(Modifier.weight(1f, fill = false))
    }
}

/** [end] at the end of line 2; a plain mark takes [markColor]. */
@Composable
internal fun RowEndSlot(
    end: RowEnd,
    markColor: Color,
) {
    when (end) {
        is RowEnd.QuickUse -> {
            val description = end.description
            MailboxQuickUse(
                end.action,
                if (description == null) Modifier else Modifier.semantics { contentDescription = description },
            )
        }

        is RowEnd.Mark -> {
            MarkSymbol(end.mark.symbol, if (end.mark.strong) OtusColors.text1 else markColor)
        }

        is RowEnd.Folder -> {
            FolderGlyph(end.color, icon = end.icon)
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
