package com.otusfoss.core.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.unit.IntSize

/** A window a test gives another [containerSize], as a turn or split screen does. */
internal class SizedWindow(
    size: IntSize = IntSize(1080, 2400),
) : WindowInfo {
    override val isWindowFocused = true
    override var containerSize by mutableStateOf(size)
}
