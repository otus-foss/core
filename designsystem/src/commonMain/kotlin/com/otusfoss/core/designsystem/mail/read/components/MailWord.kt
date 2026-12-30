package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Immutable
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.jetbrains.compose.resources.DrawableResource

/**
 * One of the [MailWords]: an [icon] and a [label], such as "3 files".
 *
 * [key] tells the words apart while their labels change. A [strong] word stands out from the others, as
 * files do. [shorter] are what can stay of the label in a narrower cell, longest first. A [yields] word,
 * such as a file's name, may fade out rather than take a row of its own. [spoken] says more than the
 * label to screen readers. Tapping the word runs [onClick], announced as [onClickLabel],
 * and [end] is an action of its own after the label, shown as its symbol. An upward drag on the word
 * pulls [pulls] open with the card's [DockPull]; leave it null for a word whose tap does not open
 * anything.
 */
@Immutable
public class MailWord(
    public val key: Any,
    public val icon: DrawableResource,
    public val label: String,
    public val strong: Boolean = false,
    public val shorter: List<String> = emptyList(),
    public val yields: Boolean = false,
    public val spoken: String = label,
    public val end: UiAction? = null,
    public val pulls: Any? = null,
    public val onClickLabel: String? = null,
    public val onClick: (() -> Unit)? = null,
)
