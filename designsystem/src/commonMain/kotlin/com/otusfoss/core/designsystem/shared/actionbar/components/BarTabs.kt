package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens

/**
 * Labelled places a page can show, such as the views of a calendar, for an [ActionBar] to hold in
 * place of its icon group. Each of [tabs] needs a symbol; the one at [selected] is current.
 */
public class BarTabs(
    public val tabs: List<UiAction>,
    public val selected: Int,
) {
    init {
        require(selected in tabs.indices) { "The selected tab must be one of the tabs" }
        require(tabs.all { it.symbol != null }) { "Every tab needs a symbol" }
    }
}

/**
 * How [BarTabs] share a bar with the primary action: the group's width, each tab's width, how much
 * of the text size's growth the labels keep, and whether the primary gives up its label for its
 * icon so the tabs have room.
 */
internal data class TabFit(
    val groupWidth: Dp,
    val tabWidth: Dp,
    val labelScale: Float,
    val iconOnly: Boolean,
)

/**
 * Fits [count] tabs into a bar [width] wide, beside a primary whose label is [primaryLabel] wide.
 * The tabs take their own width, then narrow to their [widestLabel]. When even that leaves no room
 * for the primary's label, the primary shows only its icon and the tabs share the rest. When that
 * rest is too narrow to tap each tab, the tabs take the whole width, and the primary goes on a row
 * of its own with its label.
 */
internal fun fitTabs(
    count: Int,
    width: Dp,
    widestLabel: Dp,
    primaryLabel: Dp,
): TabFit {
    val labelInsets = ActionBarTokens.tabLabelInset * 2
    val around = ActionBarTokens.tabPadding * 2 + ActionBarTokens.tabSpacing * (count - 1)
    val natural = maxOf(ActionBarTokens.tabWidth, widestLabel + labelInsets)
    val narrowest = maxOf(Sizes.touchTarget, widestLabel + labelInsets)
    val primary = ActionBarTokens.labelInset + primaryLabel + ActionBarTokens.labelEnd
    val besideLabel = width - primary - ActionBarTokens.gap - around
    if (besideLabel >= narrowest * count) {
        val tab = minOf(natural, besideLabel / count)
        return TabFit(tab * count + around, tab, labelScale = 1f, iconOnly = false)
    }
    val group = width - ActionBarTokens.gap - ActionBarTokens.collapsedActionWidth
    val beside = (group - around) / count
    val ownRow = beside < Sizes.touchTarget
    val tab = if (ownRow) (width - around) / count else beside
    val scale = ((tab - labelInsets) / widestLabel).coerceAtMost(1f)
    return TabFit(if (ownRow) width else group, tab, scale, iconOnly = !ownRow)
}
