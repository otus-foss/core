package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.mail.read.components.MailWord
import com.otusfoss.core.designsystem.mail.read.components.ScrollingColumn
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.resources.symbol_download
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens

/**
 * A mail's [files] as the first word of its row. A single file shows its name, which opens it, with an
 * arrow that saves it. Several show how many there are, and a tap runs [onToggle], which opens or
 * closes the [AttachmentRows] above the row, and an upward drag pulls [pulls] open. Their [size] together
 * is for screen readers.
 */
public fun attachmentWord(
    files: List<AttachmentFile>,
    size: String,
    open: Boolean,
    onToggle: () -> Unit,
    actions: AttachmentActions,
    pulls: Any? = null,
): MailWord {
    val only = files.singleOrNull()
    if (only == null) {
        val label = "${files.size} files"
        return MailWord(
            FilesKey,
            Res.drawable.symbol_attach_file,
            label,
            strong = true,
            spoken = "$label, $size",
            onClickLabel = if (open) "Hide the files" else "Show the files",
            onClick = onToggle,
            pulls = pulls,
        )
    }
    return MailWord(
        FilesKey,
        only.kind.icon,
        only.name,
        strong = true,
        yields = true,
        spoken = "${only.name}, $size",
        end = UiAction("Save ${only.name}", Res.drawable.symbol_download) { actions.onSave(0) },
        onClickLabel = "Open the file",
        onClick = { actions.onOpen(0) },
    )
}

/**
 * Several [files] of a mail, each with its picture and its own save, over Save all. They scroll where they
 * do not fit.
 */
@Composable
public fun AttachmentRows(
    files: List<AttachmentFile>,
    actions: AttachmentActions,
    modifier: Modifier = Modifier,
) {
    ScrollingColumn(modifier) {
        files.forEachIndexed { index, file ->
            FileRow(file, { actions.onOpen(index) }, { actions.onSave(index) }, contentPadding = fileInset)
        }
        Box(
            Modifier.fillMaxWidth().heightIn(min = ReadTokens.saveAllHeight).padding(end = ReadTokens.lineEnd),
            contentAlignment = Alignment.CenterEnd,
        ) {
            StripButton("Save all", icon = null, ReadTokens.lineButtonHeight, actions.onSaveAll, outlined = false)
        }
    }
}

private data object FilesKey

private val fileInset = PaddingValues(start = ReadTokens.fileStart, end = ReadTokens.fileEnd)
