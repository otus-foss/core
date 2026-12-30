package com.otusfoss.core.designsystem.shared.filters.components

import androidx.compose.runtime.Composable
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_filter_list
import com.otusfoss.core.designsystem.resources.symbol_filter_list_off
import com.otusfoss.core.designsystem.shared.actionbar.components.ActionBar
import com.otusfoss.core.designsystem.shared.actionbar.components.BarAction
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction

/**
 * An [ActionBar] in place of a page's own while filters fill the page's grown control panel: Show
 * as its primary, and Reset as its first icon, greyed out while [resetEnabled] is false. Up to two
 * [more] actions follow it, such as one that saves the filters.
 */
@Composable
public fun FilterShowBar(
    applyLabel: String,
    onApply: () -> Unit,
    onReset: () -> Unit,
    applyEnabled: Boolean = true,
    resetEnabled: Boolean = true,
    more: List<UiAction> = emptyList(),
) {
    ActionBar(
        BarAction(UiAction(applyLabel, Res.drawable.symbol_filter_list, enabled = applyEnabled, onClick = onApply)),
        secondary =
            listOf(
                BarAction(
                    UiAction(
                        "Reset filters",
                        Res.drawable.symbol_filter_list_off,
                        enabled = resetEnabled,
                        onClick = onReset,
                    ),
                ),
            ) + more.map { BarAction(it) },
    )
}
