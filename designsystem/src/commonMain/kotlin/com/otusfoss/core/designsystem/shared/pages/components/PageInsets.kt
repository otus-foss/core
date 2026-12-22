package com.otusfoss.core.designsystem.shared.pages.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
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
 * Widens a part of a page body over the inset [pageSideInset] gives it, such as a list of swiped rows,
 * so what shows behind a row reaches the page's sides. Give each row that inset back, so it stays put.
 */
public fun Modifier.acrossPageInset(): Modifier =
    layout { measurable, constraints ->
        val inset = PageTokens.pageInset.roundToPx()
        val placeable = measurable.measure(constraints.offset(horizontal = inset * 2))
        layout(placeable.width - inset * 2, placeable.height) { placeable.place(-inset, 0) }
    }
