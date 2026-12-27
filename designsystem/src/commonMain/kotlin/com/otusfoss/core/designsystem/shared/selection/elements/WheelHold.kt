package com.otusfoss.core.designsystem.shared.selection.elements

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

/**
 * The wheels of one sheet. A sheet that is done while one still spins asks it to [settle], so what is
 * saved is what the wheel showed.
 */
internal class WheelHold {
    val wheels = mutableListOf<() -> Unit>()

    /** Stops every wheel on its centered row and chooses it. Always true, for a sheet's `beforeDone`. */
    fun settle(): Boolean {
        wheels.forEach { it() }
        return true
    }
}

/** The hold of the sheet whose wheels are composing. */
internal val LocalWheelHold = compositionLocalOf<WheelHold?> { null }

/** Joins the wheel that [scroll] scrolls through [size] options to its sheet's [WheelHold]. */
@Composable
internal fun SettlesWithSheet(
    scroll: LazyListState,
    size: Int,
    selected: Int,
    positioning: () -> Boolean,
    choose: (Int) -> Unit,
) {
    val settle by rememberUpdatedState {
        // A turn to a tapped option is left alone: that option is chosen already.
        val row = scroll.centeredIndex().takeUnless { positioning() }
        if (row != null && (scroll.isScrollInProgress || row % size != selected)) {
            scroll.requestScrollToItem(row)
            choose(row)
        }
    }
    val hold = LocalWheelHold.current
    DisposableEffect(hold) {
        val wheel = { settle() }
        hold?.wheels?.add(wheel)
        onDispose { hold?.wheels?.remove(wheel) }
    }
}
