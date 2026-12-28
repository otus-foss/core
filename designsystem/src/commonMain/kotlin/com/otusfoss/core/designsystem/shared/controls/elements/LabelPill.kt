package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.LabelTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import org.jetbrains.compose.resources.DrawableResource

/**
 * A read-only pill that names something an item belongs to, such as a folder, quietly in `text2`
 * with a `bgLight` outline.
 */
@Composable
internal fun LabelPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
) {
    val color = OtusColors.text2
    Row(
        modifier
            .labelHeight(largeText = LocalDensity.current.fontScale > 1f)
            .border(Sizes.borderWidth, OtusColors.bgLight, CircleShape)
            .padding(horizontal = LabelTokens.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(LabelTokens.iconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides color) {
            if (icon != null) Symbol(icon, size = LabelTokens.iconSize)
            FadingText(text, Modifier, color, LabelTokens.textSize, style = LocalTextStyle.current)
        }
    }
}

/** Fixed at the usual text size. Larger text would be cut off there, so the pill grows around it. */
private fun Modifier.labelHeight(largeText: Boolean): Modifier =
    if (largeText) heightIn(min = LabelTokens.height) else height(LabelTokens.height)
