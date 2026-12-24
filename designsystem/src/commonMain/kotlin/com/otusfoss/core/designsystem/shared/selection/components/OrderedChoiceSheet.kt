package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.folders.elements.nestedByPath
import com.otusfoss.core.designsystem.shared.overlays.components.ClearAction
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFootnote
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetRowInset
import com.otusfoss.core.designsystem.shared.reorder.components.ReorderableColumn
import com.otusfoss.core.designsystem.shared.reorder.components.ReorderableScope
import com.otusfoss.core.designsystem.shared.rows.components.SheetRow
import com.otusfoss.core.designsystem.shared.rows.elements.RowCaption
import com.otusfoss.core.designsystem.shared.rows.elements.nestIndent
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * Chooses an ordered list. The chosen values come first, in order: drag a handle to move one, or tap
 * it to take it out. Each group of the other [choices] follows, with nested folders indented under
 * their parents by their depth, and tapping one adds it to the end. Values in [selected] without a choice, such as
 * a folder that failed to load, stay saved after the shown ones. [keyOf] gives a value's key. At
 * most [limit] show: once that many are chosen, the others wait until one is taken out.
 */
@Composable
public fun <T> OrderedChoiceSheet(
    title: String,
    selected: List<T>,
    choices: List<OrderedChoice<T>>,
    keyOf: (T) -> String,
    onApply: (List<T>) -> Unit,
    onDismiss: () -> Unit,
    limit: Int = Int.MAX_VALUE,
) {
    var draft by rememberSaveable { mutableStateOf(selected.map(keyOf)) }
    val shown = draft.mapNotNull { key -> choices.firstOrNull { it.key == key } }
    val values = selected.associateBy(keyOf) + choices.associate { it.key to it.value }
    val full = shown.size >= limit
    SheetFrame(
        title,
        onDismiss,
        done =
            UiAction("Done", onClick = {
                onApply(draft.mapNotNull(values::get))
                onDismiss()
            }),
        leadingAction = { finish -> ClearAction({ draft = emptyList() }, finish) },
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = SheetTokens.inset)) {
            RowCaption("Shown", Modifier.sheetRowInset())
            if (shown.isEmpty()) SheetFootnote("Nothing shown yet.", Modifier.sheetInset())
            ReorderableColumn(
                shown,
                key = { it.key },
                onMove = { from, to -> draft = draft.reordered(shown.map { it.key }, from, to) },
                background = OtusColors.bgDark,
            ) { choice ->
                ShownChoice(choice) { draft = draft - choice.key }
            }
            AvailableChoices(choices.filter { it.key !in draft }) { key -> if (!full) draft = draft + key }
            if (full && choices.size > shown.size) {
                SheetFootnote("Take one out to add another.", Modifier.sheetInset())
            }
        }
    }
}

/** A chosen value, checked, with the handle that moves it. */
@Composable
private fun <T> ReorderableScope.ShownChoice(
    choice: OrderedChoice<T>,
    onRemove: () -> Unit,
) = SheetRow(
    choice.icon,
    choice.label,
    onRemove,
    checked = true,
    toggles = true,
    last = { DragHandle(choice.label) },
)

@Composable
private fun <T> AvailableChoices(
    choices: List<OrderedChoice<T>>,
    onAdd: (String) -> Unit,
) {
    choices.groupBy { it.group }.forEach { (group, options) ->
        RowCaption(group, Modifier.sheetRowInset())
        options.nestedByPath { it.path }.forEach { (choice, name, depth) ->
            SheetRow(
                choice.icon,
                name,
                { onAdd(choice.key) },
                Modifier.nestIndent(PageTokens.nestIndent, depth),
                toggles = true,
            )
        }
    }
}

/** The keys with the shown one at [from] moved to [to]; keys the sheet cannot show stay at the end. */
private fun List<String>.reordered(
    shown: List<String>,
    from: Int,
    to: Int,
): List<String> {
    val rest = shown.filterIndexed { index, _ -> index != from }
    return rest.take(to) + shown[from] + rest.drop(to) + (this - shown.toSet())
}
