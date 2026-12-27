package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.LocalContentColor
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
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
 * readers. [look] can keep the selection gray.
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
    look: ChipLook = ChipLook.Accent,
    leading: (@Composable () -> Unit)? = null,
) {
    Chip(ChipLabel(label), onClick, modifier, selected, enabled, role, look, leading)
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
    look: ChipLook = ChipLook.Accent,
    leading: (@Composable () -> Unit)? = null,
) {
    ChipFrame(
        onClick,
        modifier.spokenAs(label),
        selected = selected,
        enabled = enabled,
        role = role,
        look = look,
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
 * one step up from what it lies on, or with [fill], and eases to its [look]'s color while [selected]. [layout]
 * sets how wide the pill is and where its content starts. A chip with a [selected] state toggles as
 * [role] says; one without, a null, or with [ChipRole.Button] is a button.
 */
@Composable
internal fun ChipFrame(
    onClick: () -> Unit,
    modifier: Modifier,
    selected: Boolean?,
    enabled: Boolean,
    role: ChipRole = ChipRole.Checkbox,
    fill: Color? = null,
    look: ChipLook = ChipLook.Accent,
    layout: ChipLayout = ChipLayout(),
    content: @Composable RowScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val on = selected == true
    val turned by animateFloatAsState(if (on) 1f else 0f, motionTween(MotionSpeed.Fast), label = "Chip")
    val light = controlIsLight
    val quiet = look == ChipLook.Quiet
    val fills = chipFills(look, fill)
    val resting = if (enabled) OtusColors.text1 else OtusColors.text3
    Box(
        modifier
            .pillMiddle()
            .sizeIn(minWidth = Sizes.touchTarget, minHeight = Sizes.touchTarget)
            .chipAction(interactions, selected, enabled, role, onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            layout
                .fillModifier()
                .reportControlVisualBounds()
                .controlPressFeedback(interactions)
                .background(lerp(fills.rest, fills.selected, turned), CircleShape)
                .strokeBorder(Sizes.borderWidth, lerp(fills.edge, fills.selected, turned), CircleShape)
                .clip(CircleShape)
                .then(layout.contentModifier()),
            horizontalArrangement = layout.arrangement(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (quiet) resting else lerp(resting, OtusColors.onAccent, turned),
                LocalContentAlpha provides 1f,
                LocalOnSelectedFill provides (on || (fill == null && light)),
                LocalOnAccent provides (on && !quiet),
                LocalSymbolSize provides ControlTokens.chipIconSize,
            ) { content() }
        }
    }
}

/** What fills and outlines a chip at rest, and what it eases to while selected. */
private class ChipFills(
    val rest: Color,
    val edge: Color,
    val selected: Color,
)

@Composable
private fun chipFills(
    look: ChipLook,
    fill: Color?,
): ChipFills {
    val control = controlColors()
    val rest = fill ?: control.fill
    val gray = OtusColors.selectedFill
    return when {
        look == ChipLook.Accent -> ChipFills(rest, fill ?: control.edge ?: rest, OtusColors.accentDark)

        // On a surface every other chip has this gray, so a quiet one at rest has no fill to stand apart from it.
        controlIsLight -> gray.copy(alpha = 0f).let { ChipFills(it, it, gray) }

        else -> ChipFills(rest, control.edge ?: rest, gray)
    }
}

/** The color of a selected [Chip]. */
public enum class ChipLook {
    /** The accent, for what narrows a list or goes into an answer. */
    Accent,

    /** The gray of a selected row, for which part of the app shows, such as an address book. */
    Quiet,
}

@Composable
internal fun ChipText(text: String) {
    ChipText(AnnotatedString(text))
}

@Composable
internal fun ChipText(text: AnnotatedString) {
    FadingText(text, Modifier, panelTextStyle().copy(color = Color.Unspecified))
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
        selected == null || role == ChipRole.Button -> {
            clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
                .readAsSelected(selected)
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

/** A button that is filled as selected, such as a filter in use, says so without becoming a toggle. */
private fun Modifier.readAsSelected(selected: Boolean?): Modifier =
    if (selected == true) semantics { this.selected = true } else this
