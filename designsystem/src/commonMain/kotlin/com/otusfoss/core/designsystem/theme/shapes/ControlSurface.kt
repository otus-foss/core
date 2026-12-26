package com.otusfoss.core.designsystem.theme.shapes

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/**
 * The fill in [shape] of a control that holds a value, such as a value button or a text field: one
 * step up from what it lies on, `bgDark` on a page and `bgLight` on a surface such as a sheet.
 */
@Composable
internal fun Modifier.controlSurface(shape: Shape): Modifier {
    val colors = controlColors()
    val filled = background(colors.fill, shape)
    return colors.edge?.let { filled.strokeBorder(Sizes.borderWidth, it, shape) } ?: filled
}

/** A control's [fill], and on a page the [edge] that shows it where the fill alone would not. */
internal class ControlColors(
    val fill: Color,
    val edge: Color? = null,
)

/** The colors of a control on whatever it lies on. */
@Composable
internal fun controlColors(): ControlColors =
    when {
        controlIsLight -> ControlColors(OtusColors.bgLight)
        LocalOnSelectedFill.current -> ControlColors(OtusColors.bgDark)
        else -> ControlColors(OtusColors.bgDark, OtusColors.surfaceEdge)
    }

/** Whether a control here is `bgLight`, so that an avatar on it can take a color that shows. */
internal val controlIsLight: Boolean
    @Composable get() = LocalOnSurface.current && !LocalOnSelectedFill.current
