package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.unit.Constraints
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.otusfoss.core.designsystem.shared.pages.components.pageSideInset
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.shapes.SurfaceSide
import com.otusfoss.core.designsystem.theme.shapes.openEdge
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The lower half of a phone showing [screen], framed in [palette], which need not be the app's
 * theme, so colors can be tried before they apply. It runs edge to edge as a page's backdrop
 * under the control panel, with a phone's metal frame and black bezel along its sides and rounded
 * bottom, so it reads as a device. A tap or a drag down grows it with [expansion] to most of the
 * screen, showing more of [screen], while a [ThemePhonePanel] can take over the page's panel; a
 * tap, a drag up, or back shrinks it again. A drag it cannot follow scrolls the page.
 *
 * [screen] is what the app shows on the phone, its parts stacked with the phone's gap. It is only
 * a picture: its parts take no taps and no focus, and a screen reader hears the phone alone.
 */
@Composable
public fun ThemePhonePreview(
    palette: OtusPalette,
    expansion: PhoneExpansion,
    modifier: Modifier = Modifier,
    screen: @Composable ColumnScope.() -> Unit,
) {
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = expansion.expanded,
        onBackCompleted = expansion::collapse,
    )
    val windowHeight = LocalWindowInfo.current.containerSize.height
    PhoneColors(palette) {
        PhonePicture(
            modifier
                .fillMaxWidth()
                .clearAndSetSemantics {
                    contentDescription = "Preview of the app in this theme"
                    onClick(if (expansion.expanded) "Shrink preview" else "Expand preview") {
                        expansion.toggle()
                        true
                    }
                }.onGloballyPositioned { phone ->
                    // Measured while shrunk, so the reach stays put as the phone grows.
                    if (expansion.progress.value == 0f) {
                        val bottom = phone.positionInWindow().y + phone.size.height
                        expansion.reach = (windowHeight * EXPANDED_SHARE - bottom).coerceAtLeast(0f)
                    }
                }.dragsPhone(expansion)
                .clickable(remember { MutableInteractionSource() }, indication = null, onClick = expansion::toggle)
                .openEdge(
                    bottomRounded(ThemeTokens.phoneRadius),
                    OtusColors.strokeBgDark,
                    setOf(SurfaceSide.Start, SurfaceSide.End, SurfaceSide.Bottom),
                ).phoneBottom(palette)
                .padding(top = PanelTokens.bottomRadius)
                .pageSideInset()
                .padding(ThemeTokens.previewPadding),
            screen,
        )
    }
}

/**
 * Shows the first [shown] of a list's [total] rows, then as many more as the phone has grown by
 * with [expansion]; the rows all have one height.
 */
internal fun Modifier.growingRows(
    expansion: PhoneExpansion,
    shown: Int,
    total: Int,
): Modifier =
    clipToBounds().layout { measurable, constraints ->
        val rows = measurable.measure(constraints.copy(maxHeight = Constraints.Infinity))
        val shrunk = rows.height * shown / total
        val height = shrunk + (expansion.reach * expansion.progress.value).roundToInt()
        layout(rows.width, min(height, rows.height)) { rows.place(0, 0) }
    }

/** How much of the window's height the grown phone reaches down to. */
private const val EXPANDED_SHARE = 0.65f
