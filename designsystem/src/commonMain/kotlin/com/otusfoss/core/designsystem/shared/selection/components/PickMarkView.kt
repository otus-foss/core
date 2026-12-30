package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_check_circle_fill
import com.otusfoss.core.designsystem.resources.symbol_radio_button_unchecked
import com.otusfoss.core.designsystem.shared.controls.elements.RowChevron
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.OnAccent
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.selection.PickTokens

/**
 * The mark of a [PickRow] on its own, for rows built from other parts, such as a folder tree row.
 * A [multiple] mark is a checkbox: unticked it has a `text2` outline, ticked it fills with
 * the accent around a tick. A check circle fills in the accent too. A single-choice mark
 * draws nothing; the row's fill is the mark.
 */
@Composable
public fun PickMarkView(mark: PickMark) {
    when (mark.style) {
        PickStyle.Card -> if (mark.multiple) CheckBox(mark.selected)
        PickStyle.CheckCircle -> CheckCircle(mark.selected)
        PickStyle.Fill -> if (mark.multiple) CheckBox(mark.selected)
        PickStyle.Check -> EndCheck(mark)
    }
}

/** The check of a chosen row; the room stays while it is not, so the row's text never moves. */
@Composable
private fun EndCheck(mark: PickMark) {
    Box(Modifier.size(Sizes.iconSize), Alignment.CenterEnd) {
        if (mark.selected) {
            CompositionLocalProvider(LocalContentColor provides OtusColors.accentLight) {
                Symbol(Res.drawable.symbol_check)
            }
        } else if (mark.opens) {
            RowChevron()
        }
    }
}

@Composable
private fun CheckCircle(selected: Boolean) {
    CompositionLocalProvider(LocalContentColor provides if (selected) OtusColors.accentLight else OtusColors.text3) {
        Symbol(if (selected) Res.drawable.symbol_check_circle_fill else Res.drawable.symbol_radio_button_unchecked)
    }
}

@Composable
private fun CheckBox(selected: Boolean) {
    val shape = RoundedCornerShape(PickTokens.markRadius)
    // One box whose outline turns into its fill, so ticking it never swaps one shape for another.
    val color by animateColorAsState(
        if (selected) OtusColors.accentDark else OtusColors.text2,
        motionTween(MotionSpeed.Fast),
    )
    Box(
        Modifier
            .size(PickTokens.markSize)
            .background(if (selected) color else Color.Transparent, shape)
            .border(PickTokens.markStroke, color, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) OnAccent { Symbol(Res.drawable.symbol_check, size = PickTokens.tickSize) }
    }
}
