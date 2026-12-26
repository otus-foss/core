package com.otusfoss.core.designsystem.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * The dim over the whole app, its bottom bar included, while a menu is open. [OtusTheme] draws it
 * instead of the menu, whose popup may go away at once, so the dim can fade out after it.
 */
internal class MenuDim {
    /** How many open menus dim the app. */
    var menus by mutableIntStateOf(0)

    /** How far each menu that the dim follows is open, from 0 to 1. */
    val followed = mutableStateListOf<() -> Float>()
}

/** The app's [MenuDim]; null in a window of its own, such as a sheet, which has already dimmed the app. */
internal val LocalMenuDim = staticCompositionLocalOf<MenuDim?> { null }

/** Draws [dim] over the element. */
@Composable
internal fun Modifier.dimmedBy(dim: MenuDim): Modifier {
    val shown by animateFloatAsState(if (dim.menus > 0) 1f else 0f, motionTween(MotionSpeed.Fast), label = "Menu dim")
    return drawWithContent {
        drawContent()
        val strength = maxOf(shown, dim.followed.maxOfOrNull { it() } ?: 0f)
        if (strength > 0f) drawRect(OtusColors.scrim, alpha = SheetTokens.SCRIM_ALPHA * strength)
    }
}

/** Dims the app while this is composed. Call it from an open menu. */
@Composable
internal fun DimsApp() {
    val dim = LocalMenuDim.current ?: return
    DisposableEffect(dim) {
        dim.menus++
        onDispose { dim.menus-- }
    }
}

/** Dims the app as far as [progress] says, for a menu that follows the finger or fades out itself. */
@Composable
internal fun DimsApp(progress: () -> Float) {
    val dim = LocalMenuDim.current ?: return
    val current by rememberUpdatedState(progress)
    DisposableEffect(dim) {
        val followed = { current() }
        dim.followed += followed
        onDispose { dim.followed -= followed }
    }
}
