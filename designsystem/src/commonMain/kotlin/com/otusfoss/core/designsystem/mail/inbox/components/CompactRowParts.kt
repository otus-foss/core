package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.mail.inbox.elements.MailboxQuickUse
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.folders.elements.FolderGlyph
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.FolderTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * [line]'s icon in [iconColor], then its [text], set at [textSize], which gets the modifier that lets
 * it shrink. The icon stands on the middle of the capitals: centered in the line, it would hang low,
 * since the line also holds the room for descenders.
 */
@Composable
internal fun RowLineText(
    line: RowLine,
    iconColor: Color,
    textSize: TextUnit,
    modifier: Modifier = Modifier,
    text: @Composable (Modifier) -> Unit,
) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(InboxTokens.markGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        line.icon?.let {
            val capMiddle = with(LocalDensity.current) { (textSize * CAP_MIDDLE).roundToPx() }
            Box(Modifier.alignBy { icon -> icon.measuredHeight / 2 + capMiddle }) { MarkSymbol(it, iconColor) }
        }
        text(Modifier.weight(1f, fill = false).alignByBaseline())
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

/** Half the height of a capital as a share of the text size, within 0.01 in every font the user can pick. */
private const val CAP_MIDDLE = 0.355f

@Composable
private fun MarkSymbol(
    resource: DrawableResource,
    color: Color,
) {
    CompositionLocalProvider(LocalContentColor provides color) { Symbol(resource, size = FolderTokens.markSize) }
}
