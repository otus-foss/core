package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.elements.sidewaysFade
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens

/**
 * Holds a single-line [field], which must use the modifier it is given. The field is then as wide as
 * its text inside a scroll that follows the cursor, so each side fades only while text is hidden past it.
 */
@Composable
internal fun FadingField(
    modifier: Modifier = Modifier,
    field: @Composable (Modifier) -> Unit,
) {
    val scroll = rememberScrollState()
    Box(modifier.sidewaysFade(scroll, ControlTokens.labelFade), propagateMinConstraints = true) {
        field(Modifier.horizontalScroll(scroll))
    }
}
