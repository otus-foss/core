package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.OnAccent
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens

/** [leading], or a check circle [markSize] wide while the row is [selected]. */
@Composable
internal fun SelectableLeading(
    selected: Boolean,
    markSize: Dp,
    leading: @Composable () -> Unit,
) {
    Crossfade(selected, animationSpec = motionTween()) { if (it) SelectedMark(markSize) else leading() }
}

/** A corner of [radius] that squares off while a selected neighbor is [joined] to it. */
@Composable
internal fun joinedCorner(
    joined: Boolean,
    radius: Dp,
): Dp = animateDpAsState(if (joined) 0.dp else radius, motionTween()).value

@Composable
private fun SelectedMark(size: Dp) {
    Box(
        Modifier.size(size).background(OtusColors.accentDark, CircleShape),
        contentAlignment = Alignment.Center,
    ) { OnAccent { Symbol(Res.drawable.symbol_check, size = ActionBarTokens.symbolSize) } }
}
