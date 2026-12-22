package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.otusfoss.core.designsystem.shared.controls.elements.LabelPill
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.rows.components.EntryCard
import com.otusfoss.core.designsystem.shared.rows.components.EntryNeighbors
import com.otusfoss.core.designsystem.shared.rows.components.EntrySize
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.shared.rows.components.RowSelection
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.people.ContactTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * A person in a sheet, without a card: the [avatar], the [title] over a `text2` [subtitle] such
 * as their preferred address. A list of people on a page uses [ContactEntry] instead.
 */
@Composable
public fun ContactRow(
    title: String,
    subtitle: String,
    avatar: ChipAvatar,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = ContactTokens.rowHeight)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = PageTokens.textInset),
        horizontalArrangement = Arrangement.spacedBy(SheetTokens.inset),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PersonAvatar(avatar, ContactTokens.avatarSize)
        ContactText(title, subtitle)
    }
}

/**
 * A person or group in a contact list, on an [EntryCard] as mail is in the inbox: the [avatar],
 * the [title] over a `text2` [subtitle], then its [end]: a detail such as "+1" for more
 * addresses and a pill, such as the shared address book the card comes from. [taps] says what a
 * tap and a hold do; null for a list that only names people, such as an event's. [size] gives a
 * short list a larger avatar and more room. While [selection] is not null the list is selecting, and a selected entry
 * turns accent with a check in place of the avatar. [neighbors] rounds the card less where other
 * entries of its run touch it.
 */
@Composable
public fun ContactEntry(
    title: String,
    subtitle: String,
    avatar: ChipAvatar,
    taps: EntryTaps?,
    modifier: Modifier = Modifier,
    selection: RowSelection? = null,
    neighbors: EntryNeighbors = EntryNeighbors(),
    end: ContactEntryEnd = ContactEntryEnd(),
    size: EntrySize = EntrySize.Compact,
) {
    EntryCard(
        taps,
        { PersonAvatar(avatar, size.avatarSize) },
        modifier,
        selection = selection,
        neighbors = neighbors,
        size = size,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContactText(title, subtitle)
        val detail = end.detail
        if (detail != null) {
            Text(detail, style = panelTextStyle(), color = OtusColors.text2, fontSize = ContactTokens.detailSize)
        }
        val label = end.label
        if (label != null) LabelPill(label.text, icon = label.icon)
    }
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

@Composable
private fun RowScope.ContactText(
    title: String,
    subtitle: String,
) {
    Column(Modifier.weight(1f)) {
        Text(title, style = panelTextStyle(), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            subtitle,
            style = panelTextStyle(),
            color = OtusColors.text2,
            fontSize = SheetTokens.detailSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
