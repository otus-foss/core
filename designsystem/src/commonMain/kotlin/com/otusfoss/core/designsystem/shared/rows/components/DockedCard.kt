package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.otusfoss.core.designsystem.theme.OnAccent
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/**
 * The corners of a [DockedCard] and of its bar, which make a bar of one line a pill. A pill has no room to
 * smooth its corners, so the card around it does not smooth them either, and the two line up.
 */
internal val DockedCardShape = RoundedCornerShape(Sizes.touchTarget / 2)

/**
 * A card with a [bar] in a shade of its own docked to its top or bottom edge, such as a list of
 * accounts over the button that connects them. Both slots take anything: the [bar] fills its width and
 * is at least a touch target tall, and a [DockedCardButton] makes the whole bar one button. A [primary]
 * bar is in the accent, for the screen's one primary action.
 */
@Composable
public fun DockedCard(
    bar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    side: DockSide = DockSide.Bottom,
    primary: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.clip(DockedCardShape)) {
        // Behind the slots, so the card's outline does not cover the bar's.
        Box(
            Modifier
                .matchParentSize()
                .background(OtusColors.bgDark)
                .border(Sizes.borderWidth, OtusColors.strokeBgDark, DockedCardShape),
        )
        Column {
            if (side == DockSide.Top) DockedBar(primary, bar)
            content()
            if (side == DockSide.Bottom) DockedBar(primary, bar)
        }
    }
}

@Composable
private fun DockedBar(
    primary: Boolean,
    content: @Composable () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.touchTarget)
            .clip(DockedCardShape)
            .background(if (primary) OtusColors.accentDark else OtusColors.bgLight)
            .border(
                Sizes.borderWidth,
                if (primary) OtusColors.accentDark else OtusColors.strokeBgDark,
                DockedCardShape,
            ),
        contentAlignment = Alignment.Center,
    ) { if (primary) OnAccent(content) else content() }
}
