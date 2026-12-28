package com.otusfoss.core.designsystem.shared.feedback.elements

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween

/**
 * The fill of loading shapes: `bgDark`, or `bgLight` where the page is that color, as in the Black
 * theme.
 */
internal val loadingFill: Color
    get() = if (OtusColors.bgDark == OtusColors.bgRegular) OtusColors.bgLight else OtusColors.bgDark

/**
 * Fades in gray shapes that hold the place of what loads, so a fast load shows little of them. Screen
 * readers hear "Loading" in place of the shapes.
 */
@Composable
internal fun Modifier.loadingShapes(): Modifier {
    val shown = remember { Animatable(0f) }
    val fade = motionTween<Float>()
    LaunchedEffect(Unit) { shown.animateTo(1f, fade) }
    return graphicsLayer { alpha = shown.value }.clearAndSetSemantics { contentDescription = "Loading" }
}
