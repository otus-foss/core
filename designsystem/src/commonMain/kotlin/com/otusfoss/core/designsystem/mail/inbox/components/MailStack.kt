package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.quietFill
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import com.otusfoss.core.designsystem.theme.typography.growingWithText

/** Keep the count inside the same tap and selection area as the messages it represents. */
@Composable
internal fun MailStack(
    count: String?,
    countColor: Color,
    countWeight: FontWeight,
    content: @Composable () -> Unit,
) {
    if (count == null) {
        content()
        return
    }
    val surface = if (LocalOnSelectedFill.current) OtusColors.selectedFill else OtusColors.bgRegular
    val page = animateColorAsState(surface, motionTween()).value
    val fill = quietFill()
    val height = InboxTokens.stackCount.growingWithText()
    val step = InboxTokens.stackStep
    val inset = InboxTokens.stackInset
    val bottom = height / 2 + step - InboxTokens.stackGap
    Box {
        if (count != "2") {
            Sheet(inset * 2, bottom - step * 2, page, lerp(page, fill, 0.65f))
        }
        Sheet(inset, bottom - step, page, fill)
        Sheet(InboxTokens.stackGap, bottom, page, page)
        Box(Modifier.padding(top = InboxTokens.stackGap, bottom = bottom)) { content() }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .clearAndSetSemantics {}
                .background(page, CircleShape)
                .padding(InboxTokens.stackSeam)
                .background(fill, CircleShape)
                .defaultMinSize(height, height)
                .padding(horizontal = InboxTokens.markGap),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                count,
                color = animateColorAsState(countColor, motionTween()).value,
                fontSize = InboxTokens.stackCountSize,
                lineHeight = EntryTokens.detailLineHeight,
                fontWeight = countWeight,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun BoxScope.Sheet(
    inset: Dp,
    bottom: Dp,
    page: Color,
    color: Color,
) {
    val shape = SmoothCornerShape(EntryTokens.radius)
    Spacer(
        Modifier
            .matchParentSize()
            .padding(horizontal = inset)
            .padding(top = InboxTokens.stackGap, bottom = bottom)
            .background(page, shape)
            .padding(bottom = InboxTokens.stackSeam)
            .background(color, shape),
    )
}
