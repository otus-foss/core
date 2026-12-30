package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot

/**
 * One page's scroll over the hours, which follows [wanted] as far as this page can go. A page with a
 * whole-day row can scroll further than one without, so pages that shared one state would pull each
 * other back. [wanted] only holds the offset: no page lays out with it, so nothing cuts it short.
 */
@Composable
internal fun rememberPageScroll(wanted: ScrollState): ScrollState {
    val page = remember(wanted) { Snapshot.withoutReadObservation { ScrollState(wanted.value) } }
    LaunchedEffect(page, wanted) {
        var agreed = wanted.value
        var shown = page.value
        var room = page.maxValue
        snapshotFlow { Triple(wanted.value, page.value, page.maxValue) }.collect {
            // Another page or code moved the offset, or this page's room changed: follow. Else a
            // change of what shows is the user's scroll here, which the other pages take over.
            when {
                wanted.value != agreed || page.maxValue != room -> page.moveTo(wanted.value)
                page.value != shown -> wanted.moveTo(page.value)
            }
            agreed = wanted.value
            shown = page.value
            room = page.maxValue
        }
    }
    return page
}

private fun ScrollState.moveTo(offset: Int) {
    dispatchRawDelta((offset - value).toFloat())
}
