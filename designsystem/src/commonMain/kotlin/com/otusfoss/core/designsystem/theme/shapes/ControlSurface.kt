package com.otusfoss.core.designsystem.theme.shapes

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors

/**
 * The fill in [shape] of a control that holds a value, such as a value button or a text field: one
 * step up from what it lies on, `bgDark` on a page and `bgLight` on a surface such as a sheet.
 */
@Composable
internal fun Modifier.controlSurface(shape: Shape): Modifier =
    when {
        controlIsLight -> background(OtusColors.bgLight, shape)
        LocalOnSelectedFill.current -> background(OtusColors.bgDark, shape)
        else -> raisedSurface(shape)
    }

/** Whether a [controlSurface] is `bgLight` here, so that an avatar on it can take a color that shows. */
internal val controlIsLight: Boolean
    @Composable get() = LocalOnSurface.current && !LocalOnSelectedFill.current
