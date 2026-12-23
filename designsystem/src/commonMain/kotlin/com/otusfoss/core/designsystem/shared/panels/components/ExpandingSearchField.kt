package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/**
 * A search button at the end of a control panel's header, beside what the header otherwise holds,
 * [resting], such as a month's pill. While [open], the button grows leftward into a field over it,
 * by the same frames as a page's title search. [placeholder] names the button and then the field.
 * The caller focuses the field through [search]'s field modifier, so a search that comes back need
 * not raise the keyboard. [clear] is the ✕ at the field's end, null while there is nothing to clear.
 */
@Composable
public fun ExpandingSearchField(
    search: PillSearch,
    placeholder: String,
    open: Boolean,
    onOpen: () -> Unit,
    clear: UiAction?,
    modifier: Modifier = Modifier,
    resting: @Composable () -> Unit,
) {
    val progress = rememberSearchExpansion(open)
    val covered by remember(open) { derivedStateOf { open && progress() >= 1f } }
    Layout(
        content = {
            Box(
                Modifier
                    .layoutId(SearchPart.Lead)
                    .leavingForSearch(progress)
                    .then(if (open) Modifier.clearAndSetSemantics {} else Modifier),
            ) {
                // Left out once the field covers it, so no tap reaches through.
                if (!covered) resting()
            }
            SearchFill(progress)
            SearchInput(search, placeholder, open, progress)
            SearchIcon(placeholder, open, onOpen, progress)
            SearchClear(clear, open, progress)
        },
        modifier = modifier.height(Sizes.touchTarget),
        measurePolicy = SearchMeasurePolicy(progress, SearchShape.Pill),
    )
}
