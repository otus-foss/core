package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_expand_less
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * A set of settings to start from: the [preset]'s title, its marks, which show at a glance what
 * it turns on and off, and a toggle that shows the [settings] it fills in, so they can be changed
 * in place. The card is one radio button. It lies flat on the page until it is [selected], when it
 * rises off it and shows a check, with the preset's note beside it.
 */
@Composable
public fun PresetCard(
    preset: PresetChoice,
    selected: Boolean,
    expanded: Boolean,
    onSelect: () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    settings: @Composable ColumnScope.() -> Unit,
) {
    val shape = SmoothCornerShape(SheetTokens.radius)
    val interactions = remember { MutableInteractionSource() }
    val fill = if (selected) OtusColors.bgDark else OtusColors.bgRegular
    Column(
        modifier
            .fillMaxWidth()
            .semantics { this.selected = selected }
            .clickable(interactions, indication = null, role = Role.RadioButton, onClick = onSelect)
            .controlPressFeedback(interactions, shape)
            .background(animateColorAsState(fill, motionTween(MotionSpeed.Fast)).value, shape)
            // The toggle's touch target already keeps the bottom edge clear.
            .padding(top = OnboardingTokens.cardPadding, bottom = Spacing.xs),
        verticalArrangement = Arrangement.spacedBy(OnboardingTokens.presetGap),
    ) {
        PresetTitle(preset, selected)
        Row(Modifier.fillMaxWidth().padding(horizontal = PageTokens.pageInset, vertical = Spacing.xs)) {
            preset.marks.forEach { Mark(it, Modifier.weight(1f)) }
        }
        CompositionLocalProvider(LocalOnSurface provides selected) {
            Column {
                Collapsible(expanded) {
                    Column(
                        Modifier
                            .padding(horizontal = PageTokens.pageInset)
                            .padding(bottom = OnboardingTokens.presetGap),
                        content = settings,
                    )
                }
                ExpandToggle(expanded) { onExpandedChange(!expanded) }
            }
        }
    }
}

@Composable
private fun PresetTitle(
    preset: PresetChoice,
    selected: Boolean,
) {
    Row(
        Modifier.sheetInset(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.inlineGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(preset.title, Modifier.weight(1f), fontSize = TypeScale.title, fontWeight = FontWeight.SemiBold)
        preset.note?.let { Text(it, color = OtusColors.text2, fontSize = TypeScale.label) }
        if (selected) {
            CompositionLocalProvider(LocalContentColor provides OtusColors.accentLight) {
                Symbol(Res.drawable.symbol_check, size = SettingTokens.iconSize)
            }
        }
    }
}

/**
 * The mark's icon in a circle, struck through from corner to corner while off,
 * over its label and the value the preset gives it.
 */
@Composable
private fun Mark(
    mark: PresetMark,
    modifier: Modifier,
) {
    Column(
        modifier.clearAndSetSemantics { contentDescription = "${mark.label}: ${mark.value}" },
        verticalArrangement = Arrangement.spacedBy(OnboardingTokens.markGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MarkIcon(mark)
        Column(
            // A long value, such as a search engine's name, reaches a little into the room beside it.
            Modifier.wrapContentWidth(unbounded = true),
            verticalArrangement = Arrangement.spacedBy(OnboardingTokens.markLineGap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MarkText(mark.label, OtusColors.text1)
            MarkText(mark.value, OtusColors.text2)
        }
    }
}

@Composable
private fun MarkText(
    text: String,
    color: Color,
) {
    Text(
        text,
        color = color,
        fontSize = TypeScale.label,
        lineHeight = SettingTokens.descriptionLineHeight,
        softWrap = false,
        maxLines = 1,
    )
}

@Composable
private fun MarkIcon(mark: PresetMark) {
    val ink = OtusColors.text1
    val faint = ink.copy(alpha = OnboardingTokens.MARK_OFF_ALPHA)
    Box(
        Modifier
            .size(OnboardingTokens.markSize)
            .background(OtusColors.bgLight, CircleShape)
            .drawWithContent {
                drawContent()
                if (!mark.on) {
                    val inset = OnboardingTokens.markStrikeInset.toPx()
                    drawLine(
                        ink,
                        Offset(inset, inset),
                        Offset(size.width - inset, size.height - inset),
                        OnboardingTokens.markStrike.toPx(),
                        StrokeCap.Round,
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides if (mark.on) ink else faint) {
            Symbol(mark.icon, size = OnboardingTokens.markIcon)
        }
    }
}

/** "See settings" or "Hide settings", one touch target tall, with the chevron that says which way it goes. */
@Composable
private fun ExpandToggle(
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    Row(
        Modifier
            .heightIn(min = Sizes.touchTarget)
            .clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
            .sheetInset(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.inlineGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (expanded) "Hide settings" else "See settings",
            fontSize = TypeScale.label,
            fontWeight = FontWeight.SemiBold,
        )
        CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
            Symbol(
                if (expanded) Res.drawable.symbol_expand_less else Res.drawable.symbol_expand_more,
                size = SettingTokens.chevronSize,
            )
        }
    }
}
