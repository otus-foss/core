package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.theme.colors.LocalOnAccent
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.controlColors
import com.otusfoss.core.designsystem.theme.shapes.controlIsLight
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A compact pill inside a non-overlapping, minimum 48 dp touch target, filled one step up from what it
 * lies on and with the accent while [selected]. [role] sets how it toggles and reads to screen
 * readers; a [ChipRole.Button] ignores [selected].
 *
 * A null [label] shows only [leading]; give the chip a content description through [modifier].
 */
@Composable
public fun Chip(
    label: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    role: ChipRole = ChipRole.Checkbox,
    leading: (@Composable () -> Unit)? = null,
) {
    Chip(ChipLabel(label), onClick, modifier, selected, enabled, role, leading)
}

/** A [Chip] whose [label] may have a quieter prefix or a detail after a divider line. */
@Composable
public fun Chip(
    label: ChipLabel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    role: ChipRole = ChipRole.Checkbox,
    leading: (@Composable () -> Unit)? = null,
) {
    ChipFrame(
        onClick,
        modifier.spokenAs(label),
        selected = selected.takeUnless { role == ChipRole.Button },
        enabled = enabled,
        role = role,
        layout = if (leading == null) ChipLayout(start = ControlTokens.chipEnd) else ChipLayout(),
    ) {
        leading?.invoke()
        if (label.text != null) ChipText(label.annotated())
        if (label.detail != null) {
            ChipDivider()
            ChipText(AnnotatedString(label.detail))
        }
    }
}

/** Reads a prefixed label as its spoken form, such as a folder's full path. */
private fun Modifier.spokenAs(label: ChipLabel): Modifier =
    if (label.prefix == null) this else semantics(mergeDescendants = true) { contentDescription = label.spoken }

/**
 * The pill and its 48 dp touch target, shared by [Chip], [IconPill], and the other pills. It is filled
 * one step up from what it lies on, or with [fill], and eases to the accent while [selected]. [layout]
 * sets how wide the pill is and where its content starts. A chip with a [selected] state toggles as
 * [role] says; one without, a null, is a button.
 */
@Composable
internal fun ChipFrame(
    onClick: () -> Unit,
    modifier: Modifier,
    selected: Boolean?,
    enabled: Boolean,
    role: ChipRole = ChipRole.Checkbox,
    fill: Color? = null,
    layout: ChipLayout = ChipLayout(),
    content: @Composable RowScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val on = selected == true
    val turned by animateFloatAsState(if (on) 1f else 0f, motionTween(MotionSpeed.Fast), label = "Chip")
    val colors = controlColors()
    val light = controlIsLight
    val rest = fill ?: colors.fill
    val edge = fill ?: colors.edge ?: rest
    val resting = if (enabled) OtusColors.text1 else OtusColors.text3
    Box(
        modifier
            .sizeIn(minWidth = Sizes.touchTarget, minHeight = Sizes.touchTarget)
            .chipAction(interactions, selected, enabled, role, onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            layout
                .fillModifier()
                .reportControlVisualBounds()
                .controlPressFeedback(interactions)
                .background(lerp(rest, OtusColors.accentDark, turned), CircleShape)
                .strokeBorder(Sizes.borderWidth, lerp(edge, OtusColors.accentDark, turned), CircleShape)
                .clip(CircleShape)
                .then(layout.contentModifier()),
            horizontalArrangement = layout.arrangement(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides lerp(resting, OtusColors.onAccent, turned),
                LocalContentAlpha provides 1f,
                LocalOnSelectedFill provides (on || (fill == null && light)),
                LocalOnAccent provides on,
                LocalSymbolSize provides ControlTokens.chipIconSize,
            ) { content() }
        }
    }
}

@Composable
internal fun ChipText(text: String) {
    ChipText(AnnotatedString(text))
}

@Composable
internal fun ChipText(text: AnnotatedString) {
    Text(text, style = panelTextStyle().copy(color = Color.Unspecified), maxLines = 1)
}

/** A thin line, shorter than the text beside it, in a color that recedes behind that text. */
@Composable
internal fun ChipDivider() {
    Box(
        Modifier
            .padding(horizontal = Spacing.iconGap)
            .size(Sizes.borderWidth, ControlTokens.chipDividerHeight)
            .background(if (LocalOnAccent.current) OtusColors.onAccent else OtusColors.bgLight),
    )
}

internal fun Modifier.chipAction(
    interactions: MutableInteractionSource,
    selected: Boolean?,
    enabled: Boolean,
    role: ChipRole,
    onClick: () -> Unit,
): Modifier =
    when {
        selected == null -> {
            clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
        }

        role == ChipRole.Radio -> {
            selectable(
                selected,
                interactions,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
        }

        else -> {
            toggleable(selected, interactions, indication = null, enabled = enabled, role = Role.Checkbox) { onClick() }
        }
    }
