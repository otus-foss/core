package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.people.ContactTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.LoadingRowTokens

/**
 * Gray shapes in place of a list's rows while it loads for the first time: a circle and two bars
 * each, as large as the avatar and lines that replace them. They fade in, so a fast load shows
 * little of them. Screen readers hear "Loading".
 */
@Composable
public fun LoadingRows(modifier: Modifier = Modifier) {
    val shown = remember { Animatable(0f) }
    val fade = motionTween<Float>()
    LaunchedEffect(Unit) { shown.animateTo(1f, fade) }
    Column(
        modifier
            .graphicsLayer { alpha = shown.value }
            .clearAndSetSemantics { contentDescription = "Loading" },
    ) {
        LoadingRowTokens.rows.forEach { (title, detail) -> LoadingRow(title, detail) }
    }
}

@Composable
private fun LoadingRow(
    titleWidth: Dp,
    detailWidth: Dp,
) {
    Row(
        Modifier.fillMaxWidth().height(ContactTokens.rowHeight).padding(horizontal = PageTokens.textInset),
        horizontalArrangement = Arrangement.spacedBy(ContactTokens.rowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(ContactTokens.avatarSize).background(OtusColors.bgDark, CircleShape))
        Column(verticalArrangement = Arrangement.spacedBy(LoadingRowTokens.lineGap)) {
            Bar(titleWidth, LoadingRowTokens.titleHeight)
            Bar(detailWidth, LoadingRowTokens.detailHeight)
        }
    }
}

@Composable
private fun Bar(
    width: Dp,
    height: Dp,
) {
    Box(Modifier.size(width, height).background(OtusColors.bgDark, RoundedCornerShape(LoadingRowTokens.barRadius)))
}
