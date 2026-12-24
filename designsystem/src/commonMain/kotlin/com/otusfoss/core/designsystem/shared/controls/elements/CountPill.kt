package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.quietFill
import com.otusfoss.core.designsystem.theme.tokens.content.LabelTokens
import com.otusfoss.core.designsystem.theme.typography.growingWithText

/**
 * A small gray capsule with a count, such as the mails in a conversation. It is decoration: the row
 * it sits in says the count in its description.
 */
@Composable
internal fun CountPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .clearAndSetSemantics {}
            .height(LabelTokens.countHeight.growingWithText())
            .background(quietFill(), CircleShape)
            .padding(horizontal = LabelTokens.countPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = OtusColors.text2,
            fontSize = LabelTokens.countTextSize,
            fontWeight = FontWeight.SemiBold,
            lineHeight = LabelTokens.countTextSize,
            maxLines = 1,
        )
    }
}
