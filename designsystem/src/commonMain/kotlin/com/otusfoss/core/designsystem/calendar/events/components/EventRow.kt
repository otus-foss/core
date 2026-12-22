package com.otusfoss.core.designsystem.calendar.events.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.day.elements.ColorBar
import com.otusfoss.core.designsystem.shared.day.elements.spokenProposed
import com.otusfoss.core.designsystem.shared.rows.components.EntryNeighbors
import com.otusfoss.core.designsystem.shared.rows.components.entryCard
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.calendar.EventRowTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * One event of a list on its own card: the [start] time over the [end] time, a bar in the
 * [color] of its [calendar], then the [title] over the [place]. A whole-day event passes the
 * words for that, such as "All day", as [start] with no [end]. A [proposed] event has a hollow
 * bar. Pass a `HoldMenu`'s `onHold` as [onLongClick] to offer actions on a held row.
 *
 * Screen readers hear the [calendar] where the bar is, and "proposed" for a proposed one, so
 * neither is told by color or shape alone. Space the rows of one day with [EventGroup], or work
 * out their [neighbors] with `entryNeighbors` in a lazy list.
 */
@Composable
public fun EventRow(
    title: String,
    start: String,
    calendar: String,
    color: FolderColor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    end: String? = null,
    place: String? = null,
    proposed: Boolean = false,
    neighbors: EntryNeighbors = EntryNeighbors(),
    onLongClick: (() -> Unit)? = null,
) {
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val spoken = "$calendar calendar".spokenProposed(proposed)
    Row(
        modifier
            .fillMaxWidth()
            .entryCard(selection = null, neighbors = neighbors)
            .combinedClickable(role = Role.Button, onLongClick = onLongClick, onClick = onClick)
            .heightIn(min = EventRowTokens.height)
            .padding(EventRowTokens.paddingHorizontal, EventRowTokens.paddingVertical),
        horizontalArrangement = Arrangement.spacedBy(EventRowTokens.contentGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EventTimes(start, end, Modifier.widthIn(min = EventRowTokens.timeWidth * scale))
        ColorBar(
            color,
            Modifier.height(EventRowTokens.barHeight * scale).semantics { contentDescription = spoken },
            hollow = proposed,
        )
        Column(Modifier.weight(1f)) {
            FadingText(title, Modifier.fillMaxWidth(), OtusColors.text1, TypeScale.body, FontWeight.SemiBold)
            if (place != null) FadingText(place, Modifier.fillMaxWidth(), OtusColors.text2, TypeScale.label)
        }
    }
}

/** The [start] time over the [end]; alone, [start] is a few words that may take two lines. */
@Composable
private fun EventTimes(
    start: String,
    end: String?,
    modifier: Modifier,
) {
    Column(modifier) {
        Text(
            start,
            color = OtusColors.text1,
            fontSize = if (end == null) TypeScale.label else TypeScale.body,
            style = panelTextStyle(),
        )
        if (end != null) Text(end, color = OtusColors.text2, fontSize = TypeScale.label, style = panelTextStyle())
    }
}
