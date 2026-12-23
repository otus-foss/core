package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Immutable
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.jetbrains.compose.resources.DrawableResource

/**
 * One word in the row above a mail's text: an [icon] and a [label], such as "3 files".
 *
 * [key] tells the words of a row apart while their labels change. A [strong] word stands out from the
 * others, as files do. [short] is what stays of the label where the row runs out of room, and a
 * [yields] word, such as a file's name, gives up its room first and fades out. [spoken] says more
 * than the label to screen readers. Tapping the word runs [onClick], announced as [onClickLabel],
 * and [end] is an action of its own after the label, shown as its symbol.
 */
@Immutable
public class MailWord(
    public val key: Any,
    public val icon: DrawableResource,
    public val label: String,
    public val strong: Boolean = false,
    public val short: String? = null,
    public val yields: Boolean = false,
    public val spoken: String = label,
    public val end: UiAction? = null,
    public val onClickLabel: String? = null,
    public val onClick: (() -> Unit)? = null,
)
