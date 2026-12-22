package com.otusfoss.core.designsystem.calendar.events.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.tokens.calendar.EventRowTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/**
 * The bar that names an event's calendar by [color], hollow for a [proposed] one, such as an
 * invitation not yet answered. [scale] makes it as tall as larger text beside it.
 */
@Composable
internal fun EventBar(
    color: FolderColor,
    proposed: Boolean,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    val sized = modifier.size(EventRowTokens.barWidth, EventRowTokens.barHeight * scale)
    val mark = color.mark
    Box(
        if (proposed) {
            sized.border(Sizes.borderWidth, mark, CircleShape)
        } else {
            sized.background(mark, CircleShape)
        },
    )
}
