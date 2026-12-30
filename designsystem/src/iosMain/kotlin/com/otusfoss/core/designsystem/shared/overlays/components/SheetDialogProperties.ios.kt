package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogProperties

internal actual fun sheetDialogProperties(): DialogProperties = DialogProperties(usePlatformDefaultWidth = false)

/** An iOS dialog has no dim of its own here, since its properties leave the scrim to the content. */
@Composable
internal actual fun UndimmedWindow() = Unit
