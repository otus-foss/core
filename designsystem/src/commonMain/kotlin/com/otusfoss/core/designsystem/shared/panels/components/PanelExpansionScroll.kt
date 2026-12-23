package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity

/** Hands scrolling that content inside the panel leaves over to the panel, so it follows on. */
internal fun PanelExpansion.scrollConnection(): NestedScrollConnection =
    object : NestedScrollConnection {
        // Once the panel follows a drag, it keeps it: content shrinking with the panel could
        // otherwise scroll again and take the rest of the drag.
        override fun onPreScroll(
            available: Offset,
            source: NestedScrollSource,
        ): Offset {
            if (!dragging || source != NestedScrollSource.UserInput || available.y == 0f) return Offset.Zero
            val before = height
            drag(available.y)
            return Offset(0f, height - before)
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
        ): Offset {
            if (source != NestedScrollSource.UserInput || available.y == 0f) return Offset.Zero
            val before = height
            drag(available.y)
            return Offset(0f, height - before)
        }

        // A drag the panel follows ends with the panel, so content inside does not fling on
        // before it settles.
        override suspend fun onPreFling(available: Velocity): Velocity {
            val held = dragging
            if (held) endDrag(available.y)
            return if (held) available else Velocity.Zero
        }

        override suspend fun onPostFling(
            consumed: Velocity,
            available: Velocity,
        ): Velocity {
            if (dragging) endDrag(available.y)
            return Velocity.Zero
        }
    }
