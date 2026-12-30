package com.otusfoss.core.designsystem.shared.pages.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.offset
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/**
 * Keeps a page clear of the navigation bar and keyboard. The top stays open: the control panel
 * draws behind the status bar and pads its own content.
 */
@Composable
public fun Modifier.belowControlPanel(): Modifier =
    windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))

/** A page body's inset from the screen's sides, clear of any display cutout there. */
@Composable
public fun Modifier.pageSideInset(): Modifier =
    windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        .padding(horizontal = PageTokens.pageInset)

/**
 * What a card, a slider, or a button on its own adds to the [pageSideInset], so its sides line up with
 * the bar that floats over a page.
 */
public fun Modifier.pageCardInset(): Modifier = padding(horizontal = PageTokens.floatInset - PageTokens.pageInset)

/** The inset of [pageSideInset] as values, wider on the side of a cutout. */
@Composable
public fun pageSidePadding(): PaddingValues =
    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues() +
        PaddingValues(horizontal = PageTokens.pageInset)

/**
 * Widens a part of a page body over its [pageSideInset], such as a list of swiped rows, so what shows
 * behind a row reaches the sides of the screen. Give each row [pageSidePadding], so it stays put.
 */
@Composable
public fun Modifier.acrossPageInset(): Modifier {
    val inset = pageSidePadding()
    return layout { measurable, constraints ->
        val left = inset.calculateLeftPadding(layoutDirection).roundToPx()
        val sides = left + inset.calculateRightPadding(layoutDirection).roundToPx()
        val placeable = measurable.measure(constraints.offset(horizontal = sides))
        layout(placeable.width - sides, placeable.height) { placeable.place(-left, 0) }
    }
}

/**
 * Scrolls a part of a page that does not scroll itself, a [Subpage] with `scrolls` false, such as one that
 * swaps its content for another. It moves under the control panel and reaches the bottom edge, as a page
 * that scrolls does. Content shorter than the page gets the page's height as its least one.
 */
@Composable
public fun Modifier.scrollAsPage(): Modifier =
    layout { measurable, constraints ->
        val top = PageTokens.rowGap.roundToPx()
        val ends = top + PageTokens.contentInset.roundToPx()
        val placeable = measurable.measure(constraints.offset(vertical = ends))
        layout(placeable.width, placeable.height - ends) { placeable.place(0, -top) }
    }.verticalScroll(rememberScrollState())
        .padding(top = PageTokens.rowGap, bottom = PageTokens.contentInset)
