package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * Labelled single-line form input, with its [note] below; a note without text shows only its mark.
 * The note's line opens and closes under the field, so what follows slides with it. A field that
 * [startsFocused] takes the focus as it appears, with the cursor after its text.
 */
@Composable
public fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    note: InputNote? = null,
    kind: InputKind = InputKind.Text,
    startsFocused: Boolean = false,
) {
    Column(modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(FormTokens.fieldGap)) {
            FieldLabel(label)
            val look = InputLook(placeholder, kind, valid = note?.valid)
            InputBox(value, onValueChange, label, look, startsFocused = startsFocused)
        }
        NoteLine(note)
    }
}

/** [note]'s text, if it has any; a note may carry only its mark, such as a server that answered. */
@Composable
private fun NoteLine(note: InputNote?) {
    val shown = note?.takeIf { it.text.isNotEmpty() }
    // The last note stays while its line closes.
    var last by remember { mutableStateOf(shown) }
    if (shown != null) last = shown
    AnimatedVisibility(
        shown != null,
        enter = expandVertically(motionTween()) + fadeIn(motionTween()),
        exit = shrinkVertically(motionTween()) + fadeOut(motionTween()),
    ) {
        val drawn = last ?: return@AnimatedVisibility
        Text(
            drawn.text,
            Modifier
                .padding(start = FormTokens.fieldInset, end = FormTokens.fieldInset, top = Spacing.iconGap)
                .semantics { if (drawn.announced) liveRegion = LiveRegionMode.Polite },
            style = panelTextStyle(),
            fontSize = SheetTokens.detailSize,
            color = OtusColors.text2,
        )
    }
}
