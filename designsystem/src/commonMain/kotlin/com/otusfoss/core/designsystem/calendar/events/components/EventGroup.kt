package com.otusfoss.core.designsystem.calendar.events.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.rows.components.EntryNeighbors
import com.otusfoss.core.designsystem.shared.rows.components.entryNeighbors
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens

/**
 * [events] as one group of cards a hairline apart, round only at the group's ends, such as the
 * people of an event. [row] draws each one with its place in the group. An [EventRow] is flat and
 * needs no group.
 */
@Composable
public fun <T> EventGroup(
    events: List<T>,
    modifier: Modifier = Modifier,
    row: @Composable (event: T, neighbors: EntryNeighbors) -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EntryTokens.gap)) {
        events.forEachIndexed { index, event -> row(event, entryNeighbors(index, events.size)) }
    }
}
