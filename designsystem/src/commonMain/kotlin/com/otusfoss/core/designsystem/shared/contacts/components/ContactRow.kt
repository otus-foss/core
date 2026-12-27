package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.LabelPill
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.rows.components.EntryDetail
import com.otusfoss.core.designsystem.shared.rows.components.EntryLines
import com.otusfoss.core.designsystem.shared.rows.components.EntryRow
import com.otusfoss.core.designsystem.shared.rows.components.EntrySize
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.shared.rows.components.EntryTitle
import com.otusfoss.core.designsystem.shared.rows.components.RowSelection
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickMarkView
import com.otusfoss.core.designsystem.shared.selection.components.PickStyle
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.people.ContactTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * A person in a sheet, without a card: the [avatar], the [title] over a `text2` [subtitle] such
 * as their preferred address, which is null while the title already is it. In a list to pick people
 * from, [picked] says whether this one is, with a check at the end. A list of people on a page uses
 * [ContactEntry] instead.
 */
@Composable
public fun ContactRow(
    title: String,
    subtitle: String?,
    avatar: ChipAvatar,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    picked: Boolean? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = ContactTokens.rowHeight)
            .openOrPick(picked, onClick)
            .padding(horizontal = PageTokens.textInset),
        horizontalArrangement = Arrangement.spacedBy(ContactTokens.rowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PersonAvatar(avatar, ContactTokens.avatarSize)
        Column(Modifier.weight(1f)) {
            FadingText(title, Modifier)
            if (subtitle != null) FadingText(subtitle, Modifier, OtusColors.text2, SheetTokens.detailSize)
        }
        if (picked != null) PickMarkView(PickMark(picked, multiple = true, PickStyle.Check))
    }
}

/** A button, or a checkbox while [picked] is not null. */
private fun Modifier.openOrPick(
    picked: Boolean?,
    onClick: () -> Unit,
): Modifier =
    if (picked == null) {
        clickable(role = Role.Button, onClick = onClick)
    } else {
        toggleable(picked, role = Role.Checkbox) { onClick() }
    }

/**
 * A person or group in a contact list, on an [EntryRow] as mail is in the inbox: the [avatar],
 * the [title] over a `text2` [subtitle], then its [end]: a detail such as "+1" for more
 * addresses and a pill, such as the shared address book the card comes from. [taps] says what a
 * tap and a hold do; null for a list that only names people, such as an event's. [size] gives a
 * short list more room. While [selection] is not null the list is selecting, and a selected entry
 * fills with a check in place of the avatar.
 */
@Composable
public fun ContactEntry(
    title: String,
    subtitle: String,
    avatar: ChipAvatar,
    taps: EntryTaps?,
    modifier: Modifier = Modifier,
    selection: RowSelection? = null,
    end: ContactEntryEnd = ContactEntryEnd(),
    size: EntrySize = EntrySize.Compact,
) {
    EntryRow(
        taps,
        { PersonAvatar(avatar, EntryTokens.avatarSize) },
        modifier,
        selection = selection,
        size = size,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EntryLines(Modifier.weight(1f)) {
            EntryTitle(title)
            EntryDetail(subtitle)
        }
        val detail = end.detail
        if (detail != null) {
            Text(detail, style = panelTextStyle(), color = OtusColors.text2, fontSize = ContactTokens.detailSize)
        }
        val label = end.label
        if (label != null) LabelPill(label.text, Modifier.atMostHalfTheRoom(), label.icon)
    }
}

/** Half of the room the row has left, so a long label leaves the name and address readable beside it. */
private fun Modifier.atMostHalfTheRoom(): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(maxWidth = constraints.maxWidth / 2))
        layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
    }

/** What a [ContactEntry] shows at its end: a `text2` [detail], such as "+2", and a [label] pill. */
public class ContactEntryEnd(
    public val detail: String? = null,
    public val label: ContactRowLabel? = null,
)

/** A [ContactEntry]'s pill, such as the shared book "Team" with a group icon. */
public class ContactRowLabel(
    public val text: String,
    public val icon: DrawableResource? = null,
)
