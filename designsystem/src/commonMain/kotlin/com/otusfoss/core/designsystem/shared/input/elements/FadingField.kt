package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.elements.sidewaysFade
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens

/**
 * Holds the inner [field] of a single-line input, for its `decorationBox`. The field is as wide as its
 * text inside a scroll that follows the cursor, so each side fades only while text is hidden past it.
 * The scroll takes part in focus, so around the input it would hide the input's focus from the caller.
 */
@Composable
internal fun FadingField(field: @Composable () -> Unit) {
    val scroll = rememberScrollState()
    Box(
        Modifier
            .fillMaxWidth()
            .sidewaysFade(scroll, ControlTokens.labelFade)
            // A field whose text fits leaves a sideways swipe to what is around it, such as the sidebar.
            .horizontalScroll(scroll, enabled = scroll.canScrollForward || scroll.canScrollBackward),
        propagateMinConstraints = true,
    ) { field() }
}
