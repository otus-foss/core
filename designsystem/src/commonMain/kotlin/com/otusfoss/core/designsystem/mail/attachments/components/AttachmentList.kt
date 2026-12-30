package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * The files of a message as an open list that sits straight on a panel: the [summary], such as
 * "3 attachments · 4.2 MB", with "Save all", then one row per file, which run the [actions]. It
 * draws no card; an [AttachmentCard] does. It runs across the whole panel, and its text and symbols
 * keep the sheet inset from both edges.
 */
@Composable
public fun AttachmentList(
    files: List<AttachmentFile>,
    summary: String,
    actions: AttachmentActions,
    modifier: Modifier = Modifier,
) {
    val inset = SheetTokens.inset
    // The save symbol, not its larger touch target, ends at the inset, under Save all.
    val rowPadding = PaddingValues(start = inset, end = inset - (Sizes.touchTarget - ReadTokens.itemIconSize) / 2)
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = ReadTokens.lineHeight).padding(horizontal = inset),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SummaryText(summary, Modifier.weight(1f))
            if (files.size > 1) {
                StripButton("Save all", icon = null, ReadTokens.lineButtonHeight, actions.onSaveAll, outlined = false)
            }
        }
        files.forEachIndexed { index, file ->
            FileRow(file, { actions.onOpen(index) }, { actions.onSave(index) }, contentPadding = rowPadding)
        }
    }
}
