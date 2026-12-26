package com.otusfoss.core.designsystem.shared.controls.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_expand_less
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens

/** The `text2` chevron at a strip's end. It points [up] or down, the way a tap moves the strip's edge. */
@Composable
internal fun StripChevron(up: Boolean) {
    val turn by animateFloatAsState(if (up) 0f else HALF_TURN, motionTween(), label = "Chevron")
    CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
        Box(Modifier.rotate(turn)) { Symbol(Res.drawable.symbol_expand_less, size = StripTokens.chevronSize) }
    }
}

private const val HALF_TURN = 180f
