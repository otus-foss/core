package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import org.jetbrains.compose.resources.DrawableResource

/**
 * Display text for a [CompactContentRow], prepared by its caller. The date and the count pill
 * never shrink, so the line text truncates first.
 */
public data class CompactRowText(
    /** Line 1, 16sp, one line, truncates first: SemiBold text1 while unread, regular text3 once read. */
    public val first: RowLine,
    /** Line 2, 14sp, one line: text2 while unread, text3 once read. */
    public val second: RowLine,
    /** The trailing date, 13sp, never cut: text2 while unread, text3 once read, unless [trailingLeads]. */
    public val trailing: String,
    /** Count pill text, or null for none. Never cut. */
    public val count: String? = null,
    public val countPlacement: CountPlacement = CountPlacement.AfterFirst,
    /**
     * Marks at the end of line 2, in this order, each 16dp with 4dp gaps. They show with and without
     * [quickUse]; beside one, the first of them go where the row is too narrow for all.
     */
    public val marks: List<RowMark> = emptyList(),
    /** Folder glyphs after the marks; the caller limits them (max 2). A [quickUse] takes their place. */
    public val folders: List<RowFolderIcon> = emptyList(),
    /** "+N" after the folders in text3 11sp when > 0. */
    public val moreFolders: Int = 0,
    /** Optional preview under line 2: 14sp text3, ellipsis, [previewLines] 0, 1 or 2. */
    public val preview: String = "",
    public val previewLines: Int = 0,
    /** What screen readers say for the row, built from what it shows. */
    public val description: String = "",
    /** The row's state for screen readers, such as "Unread". */
    public val stateLabel: String = "",
    /** A [MailboxQuickUse], such as a code to copy, that ends line 2 after the [marks] in place of the folders. */
    public val quickUse: UiAction? = null,
    /** A spoken name when the shortcut's visible label alone does not describe the action. */
    public val quickUseDescription: String? = null,
    /** The list is ordered by [trailing], such as by a coming date, so it draws in text1, also once read. */
    public val trailingLeads: Boolean = false,
)

/** Where a [CompactRowText.count] pill sits. */
public enum class CountPlacement { AfterFirst, AfterSecond, BeforeTrailing }

/** One line of a [CompactContentRow]. [icon], when set, comes first, such as a reply arrow. */
public data class RowLine(
    public val parts: List<RowTextPart>,
    public val icon: DrawableResource? = null,
)

/** [quiet] parts use text3 instead of the line's color. */
public data class RowTextPart(
    public val text: String,
    public val quiet: Boolean = false,
)

/**
 * A state icon at the end of a [CompactContentRow]'s second line. [Invite] marks a calendar
 * invitation apart from [Attachment], so an invite does not look like any other file.
 */
public enum class RowMark { Answered, Attachment, Invite, Flagged, ReadLater }

/**
 * A folder an item is in, drawn as [icon] or in [color]; see
 * [com.otusfoss.core.designsystem.shared.folders.elements.FolderGlyph].
 */
public data class RowFolderIcon(
    public val color: FolderColor?,
    public val icon: DrawableResource = Res.drawable.symbol_folder,
)

/** How a [CompactContentRow] line draws its text. */
internal class LineStyle(
    val color: Color,
    val size: TextUnit,
    val lineHeight: TextUnit,
    val weight: FontWeight = FontWeight.Normal,
)
