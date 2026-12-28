package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.DialogProperties

// The sheet's own Scrim dims the page, so the dialog must not dim it a second time.
internal actual fun sheetDialogProperties(): DialogProperties =
    DialogProperties(usePlatformDefaultWidth = false, scrimColor = Color.Transparent)

/** The iOS dialog takes its dim from its properties, so there is no window to undim. */
@Composable
internal actual fun UndimmedWindow() = Unit
