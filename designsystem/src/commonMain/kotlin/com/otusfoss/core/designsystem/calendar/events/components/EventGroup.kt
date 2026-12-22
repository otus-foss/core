package com.otusfoss.core.designsystem.calendar.events.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.rows.components.EntryNeighbors
import com.otusfoss.core.designsystem.shared.rows.components.entryNeighbors
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens

/**
 * The [events] of one day as one group: cards a hairline apart, round only at the group's ends.
 * [row] draws each one with its place in the group, usually as an [EventRow]. For a long list,
 * use lazy items with `entryNeighbors` instead.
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
