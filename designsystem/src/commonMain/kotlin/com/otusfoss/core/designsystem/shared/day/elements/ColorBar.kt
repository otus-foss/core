package com.otusfoss.core.designsystem.shared.day.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/**
 * The bar in a calendar's [color] before what belongs to it, [hollow] before something only
 * proposed, such as an invitation not yet answered. It is as faint as a declined event's at a [declined]
 * of 1. The caller sets its height.
 */
@Composable
internal fun ColorBar(
    color: FolderColor,
    modifier: Modifier,
    hollow: Boolean = false,
    declined: Float = 0f,
) {
    val mark = color.mark.faintBy(declined)
    val sized = modifier.width(DayTokens.barWidth)
    Box(
        if (hollow) {
            sized.border(Sizes.borderWidth, mark, CircleShape)
        } else {
            sized.background(mark, CircleShape)
        },
    )
}
