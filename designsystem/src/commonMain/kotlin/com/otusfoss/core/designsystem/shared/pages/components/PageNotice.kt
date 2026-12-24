package com.otusfoss.core.designsystem.shared.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * A quiet line across a page about something that isn't as it should be, such as "You're offline",
 * after its [icon]. The [text] wraps, and its first line is level with the icon. Screen readers read it
 * when it appears.
 */
@Composable
public fun PageNotice(
    icon: DrawableResource,
    text: String,
    modifier: Modifier = Modifier,
) {
    val line = with(LocalDensity.current) { TypeScale.bodyLineHeight.toDp() }
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = PageTokens.textInset)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(Spacing.l),
    ) {
        CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
            Box(Modifier.heightIn(min = line), Alignment.Center) { Symbol(icon, size = Sizes.iconSize) }
        }
        Text(
            text,
            Modifier.weight(1f),
            OtusColors.text2,
            style = wholeLineStyle(TypeScale.label, TypeScale.bodyLineHeight),
        )
    }
}
