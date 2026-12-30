package com.otusfoss.core.designsystem.mail.inbox.components

import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.resources.symbol_bookmark_fill
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.resources.symbol_flag
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import org.jetbrains.compose.resources.DrawableResource

/**
 * Display text for a [CompactContentRow], prepared by its caller. The date and the count pill
 * never shrink, so the line text fades out first.
 */
public data class CompactRowText(
    /** Line 1, 16sp: SemiBold text1 while unread, regular text2 once read. */
    public val first: RowLine,
    /** Line 2, 14sp: text2 while unread, text3 once read. */
    public val second: RowLine,
    /**
     * The trailing date, 14sp, never cut: text1 while unread, text3 once read, unless [trailingLeads].
     * Empty where [end] says the time that matters, and the first line then takes its room.
     */
    public val trailing: String,
    /** Count pill text, or null for none. Never cut. */
    public val count: String? = null,
    public val countPlacement: CountPlacement = CountPlacement.AfterFirst,
    /** The one thing that ends line 2, or null for none. */
    public val end: RowEnd? = null,
    /** Optional preview under line 2: 14sp text3 on up to [previewLines] lines, 0, 1 or 2. */
    public val preview: String = "",
    public val previewLines: Int = 0,
    /** What screen readers say for the row, which can name more than the row shows. */
    public val description: String = "",
    /** The row's state for screen readers, such as "Unread". */
    public val stateLabel: String = "",
    /** The list is ordered by [trailing], such as by a coming date, so it draws in text1, also once read. */
    public val trailingLeads: Boolean = false,
)

/** Where a [CompactRowText.count] pill sits. */
public enum class CountPlacement { AfterFirst, AfterSecond, BeforeTrailing, Stack }

/** One line of a [CompactContentRow]. [icon], when set, comes first, such as a reminder's bell. */
public data class RowLine(
    public val text: String,
    public val icon: DrawableResource? = null,
)

/** What ends a [CompactContentRow]'s second line. A row has room for one, so its caller picks. */
public sealed interface RowEnd {
    /** A shortcut the reader can tap, such as a code to copy. */
    public class QuickUse(
        public val action: UiAction,
        /** A spoken name when the visible label alone does not describe the action. */
        public val description: String? = null,
    ) : RowEnd

    public data class Mark(
        public val mark: RowMark,
    ) : RowEnd

    /**
     * A folder the item is in, drawn as [icon] or in [color]; see
     * [com.otusfoss.core.designsystem.shared.folders.elements.FolderGlyph].
     */
    public data class Folder(
        public val color: FolderColor?,
        public val icon: DrawableResource = Res.drawable.symbol_folder,
    ) : RowEnd
}

/**
 * A state icon at the end of a [CompactContentRow]'s second line. A [strong] one stays text1 in a read
 * row, since it is what the user marked. [Invite] marks a calendar invitation apart from [Attachment],
 * so an invite does not look like any other file.
 */
public enum class RowMark(
    internal val symbol: DrawableResource,
    internal val strong: Boolean = false,
) {
    Invite(Res.drawable.symbol_event),
    Flagged(Res.drawable.symbol_flag, strong = true),
    ReadLater(Res.drawable.symbol_bookmark_fill, strong = true),
    Attachment(Res.drawable.symbol_attach_file),
}
