package com.otusfoss.core.designsystem.calendar.events.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.rows.components.EntryCard
import com.otusfoss.core.designsystem.shared.rows.components.EntryNeighbors
import com.otusfoss.core.designsystem.shared.rows.components.EntrySize
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * One invitation of a list on its own card, as mail is in the inbox: the organizer's [avatar], the
 * [title] with the [date] at its end, and under them the [line] that says who invites and when.
 * Pass a `HoldMenu`'s `onHold` as [onLongClick] to offer the answers on a held entry. Space entries
 * [EntryTokens.gap] apart and work out their [neighbors] with `entryNeighbors`.
 */
@Composable
public fun InvitationEntry(
    title: String,
    line: String,
    date: String,
    avatar: ChipAvatar,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    neighbors: EntryNeighbors = EntryNeighbors(),
    onLongClick: (() -> Unit)? = null,
) {
    EntryCard(
        EntryTaps(onClick, onLongClick),
        { PersonAvatar(avatar, EntryTokens.comfortableAvatarSize) },
        modifier,
        neighbors = neighbors,
        size = EntrySize.Comfortable,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(EntryTokens.contentGap)) {
                FadingText(title, Modifier.weight(1f), OtusColors.text1, TypeScale.body, FontWeight.SemiBold)
                Text(date, color = OtusColors.text2, fontSize = TypeScale.detail, style = panelTextStyle())
            }
            FadingText(line, Modifier.fillMaxWidth(), OtusColors.text2, TypeScale.label)
        }
    }
}
