package com.otusfoss.core.designsystem.shared.people.elements

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import com.otusfoss.core.designsystem.theme.colors.OtusColors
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
    fill: Color = avatarFill(0),
    symbol: DrawableResource? = null,
    content: Color = OtusColors.text1,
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
 * The fill of a generated avatar with [colorIndex]: the theme's `bgLight`, a grey a step toward
 * `bgDark`, or one a step toward `text3`. A list of people stays neutral instead of taking the
 * accent, and every fill shows on the raised cards rows sit on.
 */
internal fun avatarFill(colorIndex: Int): Color =
    when (colorIndex) {
        1 -> OtusColors.bgLight
        2 -> lerp(OtusColors.bgLight, OtusColors.text3, AvatarTokens.FILL_STEP)
        else -> lerp(OtusColors.bgLight, OtusColors.bgDark, AvatarTokens.FILL_STEP)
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
