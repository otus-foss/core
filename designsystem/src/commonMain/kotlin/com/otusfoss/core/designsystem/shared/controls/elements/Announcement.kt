package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** [text] for screen readers alone, read out when it appears or changes, where nothing on screen says it. */
@Composable
public fun Announcement(text: String) {
    // A node without any size is left out of what screen readers see.
    Box(
        Modifier.size(1.dp).semantics {
            contentDescription = text
            liveRegion = LiveRegionMode.Polite
        },
    )
}
