package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalViewConfiguration
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetControlInset
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * A [SheetFrame] that picks from a list: [search], such as a `PickerSearch`, stays above the
 * [content], whose rows run from side to side and may end with a [SheetFootnote]. [done] finishes the sheet,
 * such as by applying the caller's draft. With [onClear], Clear sits opposite Done, and a second
 * Clear tap within the double-tap timeout also runs [done]. The sheet is as tall as its content and
 * scrolls it. Content that [scrolls] itself, such as a lazy list, gets no scroll from the sheet and at
 * most the sheet's whole height, which content that fills its room, such as a date picker, takes.
 */
@Composable
public fun ListSheet(
    title: String,
    onDismiss: () -> Unit,
    done: UiAction = UiAction("Done", onClick = onDismiss),
    onClear: (() -> Unit)? = null,
    search: (@Composable () -> Unit)? = null,
    scrolls: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    SheetFrame(
        title,
        onDismiss,
        done = done,
        leadingAction = onClear?.let { clear -> { finish -> ClearAction(clear, finish) } },
    ) {
        Column(
            Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(SheetTokens.gap),
        ) {
            if (search != null) Box(Modifier.sheetControlInset()) { search() }
            Column(
                Modifier.weight(1f, fill = false).listScroll(scrolls).selectableGroup(),
                content = content,
            )
        }
    }
}

/** A `text2` note at the end of a [ListSheet]'s list that explains the choice. */
@Composable
public fun SheetFootnote(text: String) {
    Text(
        text,
        Modifier.sheetInset().padding(vertical = SheetTokens.gap),
        color = OtusColors.text2,
        fontSize = SheetTokens.detailSize,
    )
}

@Composable
private fun Modifier.listScroll(scrollsItself: Boolean): Modifier =
    // The room below the last row scrolls with the list, so rows never stop short of the sheet's end.
    (if (scrollsItself) this else verticalScroll(rememberScrollState())).padding(bottom = SheetTokens.inset)

/** Clear, which clears on every tap; a quick second tap also runs [onApply]. */
@Composable
internal fun ClearAction(
    onClear: () -> Unit,
    onApply: () -> Unit,
) {
    SheetHeaderAction("Clear", rememberRepeatedClear(onClear, onApply), color = OtusColors.text2, strong = false)
}

@Composable
private fun rememberRepeatedClear(
    onClear: () -> Unit,
    onApply: () -> Unit,
): () -> Unit {
    val timeout = LocalViewConfiguration.current.doubleTapTimeoutMillis.milliseconds
    var lastClear by remember { mutableStateOf<TimeMark?>(null) }
    return {
        onClear()
        if (lastClear?.let { it.elapsedNow() <= timeout } == true) {
            lastClear = null
            onApply()
        } else {
            lastClear = TimeSource.Monotonic.markNow()
        }
    }
}
