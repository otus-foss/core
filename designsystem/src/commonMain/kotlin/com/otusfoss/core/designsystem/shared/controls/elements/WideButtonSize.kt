package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens

/** Makes a button at the bottom of a page or a form as wide as its place and as tall as the main button. */
public fun Modifier.wideButtonSize(): Modifier = fillMaxWidth().heightIn(min = ActionBarTokens.height)
