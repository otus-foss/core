package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * [rows] on one `bgRegular` card with rounded corners, a `bgLight` line between each two. A
 * [raised] group sits on a page instead of a sheet, so it takes `bgDark` with a `strokeBgDark` outline.
 */
@Composable
public fun RowGroup(
    rows: List<@Composable () -> Unit>,
    modifier: Modifier = Modifier,
    raised: Boolean = false,
) {
    val shape = SmoothCornerShape(SheetTokens.rowRadius)
    val line = if (raised) OtusColors.strokeBgDark else OtusColors.bgLight
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (raised) OtusColors.bgDark else OtusColors.bgRegular)
            .raisedOutline(raised, shape),
    ) {
        CompositionLocalProvider(LocalOnSurface provides true) {
            rows.forEachIndexed { index, row ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(Sizes.borderWidth).background(line))
                row()
            }
        }
    }
}

private fun Modifier.raisedOutline(
    raised: Boolean,
    shape: Shape,
): Modifier = if (raised) strokeBorder(Sizes.borderWidth, OtusColors.strokeBgDark, shape) else this
