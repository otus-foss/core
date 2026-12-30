package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.pointerInput
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens

/**
 * [content] as a picture of a screen: a real part in it, such as a button, takes no taps and no
 * focus. A tap goes to the phone that [modifier] makes of it.
 */
@Composable
internal fun PhonePicture(
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier) {
        Column(
            Modifier.fillMaxWidth().focusProperties { onEnter = { cancelFocusChange() } }.focusGroup(),
            verticalArrangement = Arrangement.spacedBy(ThemeTokens.previewGap),
            content = content,
        )
        // Over the content, so its parts are not hit; what holds the picture still is.
        Box(Modifier.matchParentSize().pointerInput(Unit) {})
    }
}
