package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type

/**
 * The keys of a field whose suggestions show in a list that takes no focus: [highlighted] is the
 * one the arrows reached, and [field] goes on what holds the field.
 */
public class SuggestionKeys<T> internal constructor(
    public val highlighted: T?,
    public val field: Modifier,
)

/**
 * [SuggestionKeys] over [choices], those shown for [query]: Down and Up move the highlight, Enter or
 * Tab runs [onChoose] for the highlighted one, and Escape runs [onDismiss]. Nothing is highlighted
 * until an arrow is pressed, so Enter keeps what was typed, and a new [query] starts over.
 */
@Composable
public fun <T> rememberSuggestionKeys(
    choices: List<T>,
    query: String,
    onChoose: (T) -> Unit,
    onDismiss: () -> Unit,
): SuggestionKeys<T> {
    var index by remember(query) { mutableIntStateOf(NONE) }
    val highlighted = choices.getOrNull(index)
    val field =
        Modifier.onPreviewKeyEvent { event ->
            val action = event.action(highlighted != null)
            if (choices.isEmpty() || action == null) return@onPreviewKeyEvent false
            if (event.type == KeyEventType.KeyDown) {
                when (action) {
                    SuggestionKey.Next -> index = (index + 1).coerceAtMost(choices.lastIndex)
                    SuggestionKey.Previous -> index = (index - 1).coerceAtLeast(0)
                    SuggestionKey.Choose -> highlighted?.let(onChoose)
                    SuggestionKey.Dismiss -> onDismiss()
                }
            }
            true
        }
    return SuggestionKeys(highlighted, field)
}

/** Scrolls this row of a list into view while it is [highlighted]. */
@Composable
public fun Modifier.keptInView(highlighted: Boolean): Modifier {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(highlighted) { if (highlighted) requester.bringIntoView() }
    return bringIntoViewRequester(requester)
}

private enum class SuggestionKey { Next, Previous, Choose, Dismiss }

/** What this key does to the list; Enter and Tab are the field's own while nothing is [highlighted]. */
private fun KeyEvent.action(highlighted: Boolean): SuggestionKey? =
    when (key) {
        Key.DirectionDown -> SuggestionKey.Next
        Key.DirectionUp -> SuggestionKey.Previous
        Key.Enter, Key.NumPadEnter -> SuggestionKey.Choose.takeIf { highlighted }
        Key.Tab -> SuggestionKey.Choose.takeIf { highlighted && !isShiftPressed }
        Key.Escape -> SuggestionKey.Dismiss
        else -> null
    }

private const val NONE = -1
