package com.otusfoss.core.designsystem.theme.shapes

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/** A `bgDark` surface inside a `strokeBgDark` outline, both in [shape], as fields and cards use. */
public fun Modifier.darkSurface(shape: Shape): Modifier =
    background(OtusColors.bgDark, shape).strokeBorder(Sizes.borderWidth, OtusColors.strokeBgDark, shape)

/**
 * A `bgDark` surface in [shape] that lies over a page, as the action bar does. It has an outline
 * only in themes whose surfaces look like their page; see
 * [surfaceEdge][com.otusfoss.core.designsystem.theme.colors.OtusPalette.surfaceEdge].
 */
internal fun Modifier.raisedSurface(shape: Shape): Modifier =
    background(OtusColors.bgDark, shape).strokeBorder(Sizes.borderWidth, OtusColors.surfaceEdge, shape)
