package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.mail.read.components.ContextLine
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens

/**
 * A mail's files in one [ContextLine]. A single file shows its name with Save, and tapping the line
 * opens it. Several show how many there are and their [size] together; tapping the line lists them
 * under it while [open], each with its picture and its own save, over Save all.
 */
@Composable
public fun AttachmentsLine(
    files: List<AttachmentFile>,
    size: String,
    open: Boolean,
    onToggle: () -> Unit,
    actions: AttachmentActions,
    modifier: Modifier = Modifier,
) {
    val only = files.singleOrNull()
    if (only != null) {
        ContextLine(
            Res.drawable.symbol_attach_file,
            only.name,
            modifier,
            detail = size,
            action = UiAction("Save") { actions.onSave(0) },
            onClickLabel = "Open the file",
        ) { actions.onOpen(0) }
        return
    }
    Column(modifier.fillMaxWidth()) {
        ContextLine(
            Res.drawable.symbol_attach_file,
            "${files.size} attachments",
            detail = size,
            open = open,
            onClickLabel = if (open) "Hide the files" else "Show the files",
            onClick = onToggle,
        )
        Collapsible(open) {
            Column(Modifier.fillMaxWidth()) {
                files.forEachIndexed { index, file ->
                    FileRow(
                        file,
                        { actions.onOpen(index) },
                        { actions.onSave(index) },
                        contentPadding = fileInset,
                    )
                }
                StripButton(
                    "Save all",
                    icon = null,
                    ReadTokens.lineButtonHeight,
                    actions.onSaveAll,
                    Modifier.align(Alignment.End).padding(end = ReadTokens.lineEnd),
                )
            }
        }
    }
}

private val fileInset = PaddingValues(start = ReadTokens.lineStart, end = ReadTokens.lineSaveEnd)
