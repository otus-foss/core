package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.darkSurface
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * A one-line strip with its [actions] as buttons, such as "Out of office until Nov 13" with Turn
 * off. Keep the text and labels short; text that does not fit fades out at its end.
 */
@Composable
public fun Banner(
    icon: DrawableResource,
    text: String,
    actions: List<UiAction>,
    modifier: Modifier = Modifier,
    iconColor: Color = OtusColors.text1,
) {
    val shape = SmoothCornerShape(ReadTokens.bannerRadius)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = ReadTokens.bannerHeight)
            .darkSurface(shape)
            .padding(start = ReadTokens.bannerStart, end = ReadTokens.bannerEnd),
        horizontalArrangement = Arrangement.spacedBy(StripTokens.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides iconColor) { Symbol(icon) }
        FadingText(text, Modifier.weight(1f), OtusColors.text2, ReadTokens.bannerTextSize)
        actions.forEach { StripButton(it.label, icon = null, ReadTokens.bannerButtonHeight, it.onClick) }
    }
}
