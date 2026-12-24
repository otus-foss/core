package com.otusfoss.core.designsystem.shared.filters.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.selection.FilterTokens

/** A gray card in a filter panel to type into, such as the one with the From and To lines. */
@Composable
public fun FilterCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = SmoothCornerShape(FilterTokens.cardRadius)
    Box(modifier.fillMaxWidth().clip(shape).background(OtusColors.bgLight)) {
        CompositionLocalProvider(LocalOnSelectedFill provides true, content = content)
    }
}
