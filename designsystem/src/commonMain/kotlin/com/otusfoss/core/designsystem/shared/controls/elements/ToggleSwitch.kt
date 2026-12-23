package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusAlpha
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/**
 * A [ToggleSwitch] that is a switch of its own, for a row that does something else when tapped, such
 * as opening a page. Screen readers hear [label] with whether it is on.
 */
@Composable
public fun ToggleSwitchButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier
            .sizeIn(minWidth = Sizes.touchTarget, minHeight = Sizes.touchTarget)
            .toggleable(checked, interactions, indication = null, role = Role.Switch, onValueChange = onCheckedChange)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        ToggleSwitch(checked, Modifier.controlPressFeedback(interactions, CircleShape))
    }
}

/**
 * An on/off switch. It only shows [checked]; the enclosing row is the toggle and supplies the
 * accessible name and switch role. A switch that is not [enabled] keeps its position in dimmer
 * colors, for a row that ignores taps.
 */
@Composable
internal fun ToggleSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val travel = SettingTokens.switchWidth - SettingTokens.switchThumb - SettingTokens.switchInset * 2
    val thumb by animateDpAsState(if (checked) travel else 0.dp, motionTween(MotionSpeed.Fast))
    val track by animateColorAsState(
        when {
            // On `selectedFill` the usual track would be the surface's own color.
            !checked -> if (LocalOnSelectedFill.current) OtusColors.bgDark else OtusColors.bgLight

            enabled -> OtusColors.accentDark

            else -> OtusColors.accentDark.copy(alpha = OtusAlpha.DISABLED)
        },
        motionTween(MotionSpeed.Fast),
    )
    Box(
        modifier
            .size(SettingTokens.switchWidth, SettingTokens.switchHeight)
            .clip(CircleShape)
            .background(track)
            .padding(SettingTokens.switchInset),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = thumb)
                .size(SettingTokens.switchThumb)
                .clip(CircleShape)
                .background(
                    when {
                        !enabled -> OtusColors.text3
                        checked -> OtusColors.onAccent
                        else -> OtusColors.text1
                    },
                ),
        )
    }
}
