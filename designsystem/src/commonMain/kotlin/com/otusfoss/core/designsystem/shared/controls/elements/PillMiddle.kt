package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.Measured
import androidx.compose.ui.layout.layout
import kotlin.math.min

/** The middle of a pill. Pills on several lines give the middle of the first line. */
private val PillMiddle = HorizontalAlignmentLine(::min)

/** Tells the layouts around a pill where its middle is. */
internal fun Modifier.pillMiddle(): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height, mapOf(PillMiddle to placeable.height / 2)) {
            placeable.place(0, 0)
        }
    }

/**
 * The middle of the first line of pills in here, or the middle of all of it when it has no pills. A row
 * whose pills may wrap to a second line aligns every child by it.
 */
public val Measured.firstPillMiddle: Int
    get() = this[PillMiddle].takeIf { it != AlignmentLine.Unspecified } ?: (measuredHeight / 2)
