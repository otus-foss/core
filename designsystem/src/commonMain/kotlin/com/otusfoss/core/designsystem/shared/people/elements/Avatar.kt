package com.otusfoss.core.designsystem.shared.people.elements

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.SymbolTone
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.people.AvatarTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * A circle with [image], or else [symbol], or else [initial] on [fill]. An empty [initial] leaves the
 * color alone. [content] colors the symbol and the initial. For a ring, such as one that separates
 * overlapping avatars, pass `Modifier.border(stroke, CircleShape)`.
 */
@Composable
public fun Avatar(
    initial: String,
    modifier: Modifier = Modifier,
    image: ImageBitmap? = null,
    size: Dp = AvatarTokens.size,
    fill: Color = avatarFill(),
    symbol: DrawableResource? = null,
    content: Color = OtusColors.text2,
) {
    Box(
        modifier.size(size).clip(CircleShape).background(fill),
        contentAlignment = Alignment.Center,
    ) {
        when {
            image != null -> AvatarPhoto(image, Modifier.matchParentSize())
            symbol != null -> AvatarSymbol(symbol, size, content)
            else -> Text(initial, style = initialsStyle(size), color = content)
        }
    }
}

/**
 * The fill of a generated avatar: `bgLight`, or the page's color where [LocalOnSelectedFill] says it
 * sits on that same gray, such as in a chip or a selected row. It eases between the two as a row
 * becomes selected.
 */
@Composable
internal fun avatarFill(): Color {
    val onGray by animateFloatAsState(if (LocalOnSelectedFill.current) 1f else 0f, motionTween(MotionSpeed.Fast))
    return lerp(OtusColors.bgLight, OtusColors.bgRegular, onGray)
}

/**
 * A third of the circle at the default text size, which at [AvatarTokens.size] is the panel's own
 * style. They grow with the user's text size as far as the circle holds them.
 */
@Composable
private fun initialsStyle(size: Dp): TextStyle {
    val style = panelTextStyle()
    val default = size == AvatarTokens.size
    val wanted = if (default) style.fontSize else (size.value * INITIALS_SCALE).sp
    val held = with(LocalDensity.current) { initialsSize(wanted, size) }
    return if (default && held == wanted) style else style.copy(fontSize = held, lineHeight = held)
}

/** [wanted] as the size of initials, cut to what a circle of [size] holds. */
internal fun Density.initialsSize(
    wanted: TextUnit,
    size: Dp,
): TextUnit {
    val most = size * MAX_INITIALS_SCALE
    return if (wanted.toDp() <= most) wanted else most.toSp()
}

private const val INITIALS_SCALE = 1f / 3

/** The largest font size, as a share of the circle, at which two wide letters such as "WW" stay inside. */
private const val MAX_INITIALS_SCALE = 0.45f

@Composable
internal fun AvatarPhoto(
    image: ImageBitmap,
    modifier: Modifier,
) {
    Image(image, contentDescription = null, modifier, contentScale = ContentScale.Crop)
}

@Composable
internal fun AvatarSymbol(
    symbol: DrawableResource,
    size: Dp,
    color: Color,
) {
    CompositionLocalProvider(LocalContentColor provides color) {
        Symbol(symbol, size = size * AvatarTokens.SYMBOL_SCALE, tone = SymbolTone.Solid)
    }
}
