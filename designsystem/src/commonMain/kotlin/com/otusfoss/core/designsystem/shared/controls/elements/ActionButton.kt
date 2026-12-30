package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.controlIsLight
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * A button of its own, such as "Connect" at the end of a form: accent while [primary], else a control's
 * fill, one step up from what it lies on. An [icon] sits before the [label]; [labelContent] draws the
 * label in its place, such as one with an avatar. A primary button that waits for input is gray.
 */
@Composable
public fun ActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    icon: DrawableResource? = null,
    labelContent: @Composable () -> Unit = { ActionLabel(label, icon) },
) {
    val interactions = remember { MutableInteractionSource() }
    val content =
        when {
            !enabled -> OtusColors.text3
            primary -> OtusColors.onAccent
            else -> OtusColors.text1
        }
    Box(
        modifier
            .clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .controlPressFeedback(interactions)
            .buttonFill(primary, enabled)
            .heightIn(min = ControlTokens.buttonHeight)
            .padding(horizontal = ControlTokens.pairInset, vertical = Spacing.iconGap),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides content,
            LocalOnSelectedFill provides (if (primary) !enabled else controlIsLight),
            content = labelContent,
        )
    }
}

/** Accent while [primary], and gray while that waits, so it still reads as a button. */
@Composable
private fun Modifier.buttonFill(
    primary: Boolean,
    enabled: Boolean,
): Modifier =
    when {
        !primary -> controlSurface(CircleShape)
        enabled -> background(OtusColors.accentDark, CircleShape)
        else -> background(OtusColors.bgLight, CircleShape)
    }

@Composable
private fun ActionLabel(
    label: String,
    icon: DrawableResource?,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(ControlTokens.buttonIconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Symbol(icon)
        Text(
            label,
            Modifier.weight(1f, fill = false),
            color = LocalContentColor.current,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            style = panelTextStyle(),
        )
    }
}
