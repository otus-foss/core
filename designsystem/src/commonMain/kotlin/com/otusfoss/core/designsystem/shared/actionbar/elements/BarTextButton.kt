package com.otusfoss.core.designsystem.shared.actionbar.elements

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * An action written as a word, in a 48 dp target, for an [ActionBar][com.otusfoss.core.designsystem.shared.actionbar.components.ActionBar]'s
 * group. A toggle passes [on]: while it is true, a pill of `selectedFill` sits behind the word,
 * the word is SemiBold, and accessibility services read it as selected.
 */
@Composable
internal fun BarTextButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    on: Boolean? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    val fill by animateFloatAsState(if (on == true) 1f else 0f, motionTween(MotionSpeed.Fast), label = "Bar word fill")
    val shape = SmoothCornerShape(ActionBarTokens.radius - ActionBarTokens.groupPadding)
    Box(
        modifier
            .heightIn(min = Sizes.touchTarget)
            .widthIn(min = Sizes.touchTarget)
            .semantics { if (on != null) selected = on }
            .clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .controlPressFeedback(interactions, shape)
            .background(OtusColors.selectedFill.copy(alpha = fill), shape)
            .padding(horizontal = ActionBarTokens.wordInset),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (enabled) OtusColors.text1 else OtusColors.text3,
            fontSize = TypeScale.body,
            fontWeight = if (on == true) FontWeight.SemiBold else FontWeight.Normal,
            style = panelTextStyle(),
            softWrap = false,
            maxLines = 1,
        )
    }
}
