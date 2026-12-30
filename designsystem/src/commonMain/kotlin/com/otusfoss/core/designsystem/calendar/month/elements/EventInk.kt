package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.shared.day.elements.slantedLines
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens

/** What drawing the events uses again on every frame of a drag. */
internal class EventInk(
    private val density: Density,
) {
    /** The outline of the shape being drawn. */
    val outline = Path()

    /** The dashed outline of a proposed event. */
    val dashes: Stroke =
        with(density) {
            val pattern = floatArrayOf(DateRoomTokens.barDash.toPx(), DateRoomTokens.barDashGap.toPx())
            Stroke(DateRoomTokens.barBorder.toPx(), pathEffect = PathEffect.dashPathEffect(pattern))
        }

    private var slantSize = Size.Unspecified
    private var slants = Path()

    /** The ground of a declined event, across the widest bar of [size]. */
    fun slants(size: Size): Path {
        if (size != slantSize) {
            slantSize = size
            slants = density.slantedLines(size)
        }
        return slants
    }
}
