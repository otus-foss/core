package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import com.otusfoss.core.designsystem.shared.controls.elements.fadeEdges
import com.otusfoss.core.designsystem.shared.pages.components.behindBar
import com.otusfoss.core.designsystem.shared.pages.components.reportClearance
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.feedback.ToastTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import kotlin.math.roundToInt

/**
 * What there is to do with a mail, on one card a gap above its action bar, where the thumb rests: a
 * [MailItem] over the [MailWords]. The card stands there at a [fold] of 0 and is gone behind the bar at 1,
 * such as while the page scrolls under it. Folded, it keeps its room in the layout but takes no taps. Its
 * parts open upward, so what was tapped stays under the thumb, up to the height it is given. Toasts float
 * above it and move with it. Where the card has a [pull], an upward drag on what [pullsOpen] opens it
 * with the finger.
 */
@Composable
public fun MailDock(
    fold: () -> Float,
    modifier: Modifier = Modifier,
    pull: DockPull? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val room = modifier.behindBar(-ActionBarTokens.barInset)
    CompositionLocalProvider(LocalDockPull provides pull) {
        MailCard(room.sunkBy(fold).then(liftsToasts(fold)), content)
    }
}

/** The surface of a [MailDock]. */
@Composable
internal fun MailCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = SmoothCornerShape(ReadTokens.itemRadius)
    // The clip keeps a pressed row's highlight inside the round corners.
    Column(modifier.fillMaxWidth().clip(shape).raisedSurface(shape), content = content)
}

/**
 * What a [MailItem] opens, above it in the same card, so the item stays where it was tapped. It takes the
 * room the rest of the card leaves, and scrolls where that is too little.
 */
@Composable
public fun ColumnScope.MailItemPart(
    open: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    DockCollapsible(open, Modifier.weight(1f, fill = false)) { ScrollingColumn(content = content) }
}

/** The full width of a card for [content], which scrolls and fades at its edges where it does not fit. */
@Composable
internal fun ScrollingColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    Column(modifier.fillMaxWidth().fadeEdges(scroll).verticalScroll(scroll), content = content)
}

/** Sinks a card behind the bar by the share [fold]; one that is out of sight takes no taps and is not read out. */
private fun Modifier.sunkBy(fold: () -> Float): Modifier =
    layout { measurable, constraints ->
        val card = measurable.measure(constraints)
        val depth = card.height + ActionBarTokens.barInset.toPx()
        layout(card.width, card.height) {
            // Placed, not moved by its layer, so that what floats above the card hears of every step.
            val sunk = fold()
            if (sunk < 1f) card.placeWithLayer(0, (depth * sunk).roundToInt()) { alpha = 1f - sunk }
        }
    }

/** Keeps toasts above a card until its [fold] is done, with room for one over an open card. */
@Composable
private fun liftsToasts(fold: () -> Float): Modifier {
    val current by rememberUpdatedState(fold)
    val stands by remember { derivedStateOf { current() < 1f } }
    if (!stands) return Modifier
    val top = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
    return Modifier.reportClearance(free = top + ToastTokens.height + ActionBarTokens.barInset * 2)
}
