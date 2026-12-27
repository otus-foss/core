package com.otusfoss.core.designsystem.shared.swipe.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Rows that slide as one, such as the selected rows of a list. The row the user drags leads, and
 * every other row given the same group shows the leader's slide, action, and flash instead of its
 * own. Only the leader runs its action on release, so give each row an action that covers the
 * whole group. Until that row is back at rest or gone, a release of another row runs nothing.
 * [sliding] is true while the leader is away from rest.
 */
@Stable
public class SwipeGroup {
    internal var lead: SwipeLead? by mutableStateOf(null)

    public val sliding: Boolean get() = lead != null

    /** Whether a released row's swipe is still running, which covers the other rows too. */
    internal var released = false
}

/** The leading row's [view], which reads its state on each call, so the rows that follow move in the same frame. */
internal class SwipeLead(
    val view: () -> SwipeView,
)

/**
 * What a row shows of a swipe: the [offset] it moved to, the [action] revealed on [side], whether a
 * release would run it when [armed], and the [flash] of a release.
 */
internal class SwipeView(
    val offset: Float,
    val action: SwipeAction?,
    val side: SwipeAnchor,
    val armed: Boolean,
    val flash: Float,
)

/**
 * The swipe a row of this group shows: its [own] while it leads or nothing slides, else the
 * leader's. A row away from rest takes the lead, and gives it up at rest or when it leaves
 * composition. Without a group the row shows its own.
 */
@Composable
internal fun SwipeGroup?.view(own: () -> SwipeView): SwipeView {
    val view = own()
    val group = this ?: return view
    val mine = remember(group, own) { SwipeLead(own) }
    val moving = view.offset != 0f
    SideEffect {
        if (moving) {
            group.lead = mine
        } else if (group.lead === mine) {
            group.lead = null
        }
    }
    DisposableEffect(group, mine) { onDispose { if (group.lead === mine) group.lead = null } }
    val lead = group.lead
    return if (lead == null || lead === mine) view else lead.view()
}
