package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.actionbar.elements.BarFade
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.pages.components.PageChrome
import com.otusfoss.core.designsystem.shared.pages.components.ReportClearance
import com.otusfoss.core.designsystem.shared.pages.components.pinnedChrome
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlin.math.roundToInt

/**
 * The bottom bar of a page: up to [MAX_SECONDARY] icon-only [secondary] actions in a group, and
 * the [primary] action in a shell beside it. Without a [context] the primary fills the shell with
 * its label; with one, it shrinks to its icon at the shell's end and the context fills the rest.
 * The whole shell then runs the primary. A bar that takes over from another, such as a page's bar
 * opening over the list's, moves its shell and action from where the other drew them in one motion;
 * see [BarEntry]. Inside a [BarMorph], the bar's group and shell move into the other bar's parts.
 * With [onAdd], a bar with room ends its group in a plus, such as where settings edit the bar.
 * A bar shown [onSurface], as an example on a card or in a sheet, fills its group one step lighter.
 * A secondary action with a [BarAction.menu] grows the group into it, as one surface with a panel
 * above the group; a drag up on the group grows it into [allActions] the same way, in step with the
 * finger.
 *
 * [tabs] take the group's place with labelled places, one selected, such as a calendar's views;
 * a bar with tabs has no [secondary] actions. Where the tabs leave no room for the primary's label,
 * or at large text, the primary shows only its icon, and screen readers still hear its label.
 */
@Composable
public fun ActionBar(
    primary: BarAction,
    modifier: Modifier = Modifier,
    secondary: List<BarAction> = emptyList(),
    context: BarContext? = null,
    onAdd: (() -> Unit)? = null,
    allActions: List<UiAction> = emptyList(),
    tabs: BarTabs? = null,
    onSurface: Boolean = false,
) {
    require(secondary.size <= MAX_SECONDARY) { "An action bar holds at most $MAX_SECONDARY secondary actions" }
    require(tabs == null || (secondary.isEmpty() && onAdd == null && allActions.isEmpty())) {
        "An action bar's tabs take the place of its other actions"
    }
    val front = rememberFrontBar(primary)
    val entry = rememberBarEntry(front)
    val parts = LocalBarParts.current
    ProvideTextStyle(panelTextStyle()) {
        if (tabs != null) {
            BoxWithConstraints(modifier.fillMaxWidth()) {
                val fit = rememberTabFit(tabs, primary.action.label, maxWidth)
                BarRow(
                    entry,
                    group = { TabGroup(tabs, fit, parts.group) },
                    shell = { PrimaryShell(primary, context, front, entry, parts.primary, iconOnly = fit.iconOnly) },
                    groupWidth = { fit.groupWidth.roundToPx() },
                )
            }
        } else {
            val add = onAdd.takeIf { secondary.size < MAX_SECONDARY }
            val hasGroup = secondary.isNotEmpty() || onAdd != null
            BarRow(
                entry,
                group = { SecondaryGroup(secondary, add, allActions, onSurface, parts.group) },
                shell = { PrimaryShell(primary, context, front, entry, parts.primary) },
                modifier = modifier,
                shellNeeds = if (secondary.any { it.symbol == null }) labelledWidth(primary.action.label) else 0.dp,
                groupWidth = { if (hasGroup) it.maxIntrinsicWidth(ActionBarTokens.height.roundToPx()) else 0 },
            )
        }
    }
}

/**
 * The [group] at the start, as wide as [groupWidth] says and nothing at 0, and the [shell] over
 * the rest, which starts from where [entry] found the bar before it. When less than [shellNeeds]
 * would be left beside the group, such as beside words at large text, the group gets a row of its
 * own above the shell, so neither is cut.
 */
@Composable
private fun BarRow(
    entry: BarEntry,
    group: @Composable () -> Unit,
    shell: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    shellNeeds: Dp = 0.dp,
    groupWidth: Density.(Measurable) -> Int,
) {
    Layout(listOf(group, shell), modifier.fillMaxWidth()) { (groups, shells), constraints ->
        val width = constraints.maxWidth
        val gap = ActionBarTokens.gap.roundToPx()
        val first = groups.single()
        val ownGroup = groupWidth(first).let { if (it > 0) it + gap else 0 }
        if (ownGroup > 0 && width - ownGroup < shellNeeds.roundToPx()) {
            val wide = (ownGroup - gap).coerceAtMost(width)
            val above = first.measure(constraints.copy(minWidth = wide, maxWidth = wide))
            val below = shells.single().measure(constraints.copy(minWidth = width, maxWidth = width))
            return@Layout layout(width, above.height + gap + below.height) {
                above.placeRelative(0, 0)
                below.placeRelative(0, above.height + gap)
            }
        }
        val shellWidth = entry.blend((width - ownGroup).toFloat()) { it.shellWidth.toFloat() }.roundToInt()
        val primary = shells.single().measure(constraints.copy(minWidth = shellWidth, maxWidth = shellWidth))
        // The group ends one gap before the shell, also while the shell moves in.
        val rest = width - shellWidth - gap
        val placedGroup = first.takeIf { rest > 0 }?.measure(constraints.copy(minWidth = rest, maxWidth = rest))
        val height = maxOf(primary.height, placedGroup?.height ?: 0)
        layout(width, height) {
            placedGroup?.placeRelative(0, (height - placedGroup.height) / 2)
            primary.placeRelative(width - shellWidth, (height - primary.height) / 2)
        }
    }
}

/** How wide the shell must be to show the primary's [label] beside its symbol. */
@Composable
private fun labelledWidth(label: String): Dp = ActionBarTokens.labelInset + titleWidth(label) + ActionBarTokens.labelEnd

/** Most secondary actions an [ActionBar] shows. */
public const val MAX_SECONDARY: Int = 3

/**
 * Places [bar] over the bottom of [content] at [actionBarInset]. [content] receives bottom padding
 * that lets its last item scroll clear of the bar and its fade; a null [bar] leaves the page as it
 * is. How high the bar reaches goes to
 * [LocalBottomClearance][com.otusfoss.core.designsystem.shared.pages.components.LocalBottomClearance], so
 * toasts float above it.
 *
 * The page fades out behind the bar. A page whose control panel grows down to the bar turns [fades]
 * off and places a [BarFade] under that panel, or the fade would cover the panel's end.
 */
@Composable
public fun ActionBarHost(
    bar: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    fades: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
) {
    var barHeight by remember { mutableIntStateOf(0) }
    val host = rememberBarHost()
    Box(modifier) {
        val density = LocalDensity.current
        val bottom = if (bar == null || barHeight == 0) 0.dp else with(density) { barHeight.toDp() } + FadeRoom
        content(PaddingValues(bottom = bottom))
        if (fades) BarFade(bottom)
        if (bar != null) {
            // Measured from the window's bottom, since padding around the host, such as for the
            // system bars, keeps the bar's own size from saying how high it reaches.
            var reach by remember { mutableIntStateOf(0) }
            ReportClearance(with(density) { reach.toDp() })
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .pinnedChrome(PageChrome.ActionBar)
                    .onSizeChanged { barHeight = it.height }
                    .onGloballyPositioned {
                        // Not boundsInRoot: a bar clipped out of view, such as the list's under an
                        // open message, has empty bounds at the top and would claim the whole height.
                        reach = (it.findRootCoordinates().size.height - it.positionInRoot().y).roundToInt()
                    }.actionBarInset(),
            ) { CompositionLocalProvider(LocalBarHost provides host) { bar() } }
        }
    }
}

/** What the fade behind a bar takes of the page, beyond the bar and the gap above it. */
internal val FadeRoom = ActionBarTokens.fadeAbove - ActionBarTokens.barInset

/** How high a hosted bar and the gap above it reach, of the bottom padding that an [ActionBarHost] gives its page. */
public fun PaddingValues.barReach(): Dp = (calculateBottomPadding() - FadeRoom).coerceAtLeast(0.dp)

/**
 * Keeps a hosted bar, or what floats above it, [ActionBarTokens.barInset] above the navigation bar
 * and keyboard, and [ActionBarTokens.barSide] from the sides.
 */
@Composable
internal fun Modifier.actionBarInset(): Modifier =
    windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
        .padding(ActionBarTokens.barSide, ActionBarTokens.barInset)
