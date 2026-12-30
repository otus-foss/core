package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.offset
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlin.math.roundToInt

/**
 * The margin on each side of seven day columns in [width] pixels: [preferred], or less on a narrow
 * screen, so each column stays a full touch target.
 */
internal fun Density.daySide(
    width: Float,
    preferred: Dp,
): Float {
    val spare = width - Sizes.touchTarget.toPx() * CalendarTokens.DAYS_PER_WEEK
    return (spare / 2).coerceIn(0f, preferred.toPx())
}

/** Pads seven day columns by their [daySide] margins. */
internal fun Modifier.daySides(preferred: Dp): Modifier =
    layout { measurable, constraints ->
        val side = daySide(constraints.maxWidth.toFloat(), preferred).roundToInt()
        val days = measurable.measure(constraints.offset(horizontal = -side * 2))
        layout(days.width + side * 2, days.height) { days.placeRelative(side, 0) }
    }
