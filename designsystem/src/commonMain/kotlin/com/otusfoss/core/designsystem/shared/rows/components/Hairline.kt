package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/**
 * A hairline along the top of this element, [inset] from both sides, separating it from the one
 * above. It draws over the content, so an opaque one does not hide it, and only while [shown] is true.
 */
public fun Modifier.topHairline(
    color: Color,
    inset: Dp = 0.dp,
    shown: () -> Boolean = { true },
): Modifier =
    drawWithContent {
        drawContent()
        if (shown()) {
            val width = SettingTokens.dividerWidth.toPx()
            // Wholly inside the element, so the line stays sharp.
            drawLine(
                color,
                Offset(inset.toPx(), width / 2),
                Offset(size.width - inset.toPx(), width / 2),
                width,
            )
        }
    }
