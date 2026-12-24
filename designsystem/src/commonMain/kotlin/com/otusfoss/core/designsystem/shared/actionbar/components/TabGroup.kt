package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle

/** The [TabFit] of [tabs] in a bar [width] wide, measured in the current font and text size. */
@Composable
internal fun rememberTabFit(
    tabs: BarTabs,
    primaryLabel: String,
    width: Dp,
): TabFit {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val base = panelTextStyle()

    fun measured(
        text: String,
        style: TextStyle,
    ): Dp =
        with(density) {
            measurer
                .measure(text, style, softWrap = false, maxLines = 1)
                .size.width
                .toDp()
        }
    val widest = tabs.tabs.maxOf { measured(it.label, base.copy(fontSize = TypeScale.detail)) }
    val primary =
        measured(primaryLabel, base.copy(fontSize = ActionBarTokens.titleSize, fontWeight = FontWeight.SemiBold))
    return fitTabs(tabs.tabs.size, width, widest, primary)
}

/**
 * The tabs in one surface, a `selectedFill` pill behind the current one that slides to the next.
 * A tab is as tall as its symbol and label need, so larger text grows the group.
 */
@Composable
internal fun TabGroup(
    tabs: BarTabs,
    fit: TabFit,
    modifier: Modifier,
) {
    val shape = SmoothCornerShape(ActionBarTokens.radius)
    // Never smaller than at the default text size; below that a label fades instead.
    val labelSize =
        TypeScale.detail * fit.labelScale.coerceAtLeast(1f / LocalDensity.current.fontScale.coerceAtLeast(1f))
    Box(
        modifier
            .heightIn(min = ActionBarTokens.height)
            .clip(shape)
            .raisedSurface(shape),
        contentAlignment = Alignment.CenterStart,
    ) {
        val position =
            animateFloatAsState(tabs.selected.toFloat(), motionTween(MotionSpeed.Fast), label = "Current tab")
        Row(
            Modifier
                .wrapContentWidth(Alignment.Start, unbounded = true)
                .padding(ActionBarTokens.tabPadding)
                .height(IntrinsicSize.Min)
                .selectableGroup()
                .slidingPill(position, fit.tabWidth),
            horizontalArrangement = Arrangement.spacedBy(ActionBarTokens.tabSpacing),
        ) {
            tabs.tabs.forEachIndexed { index, tab ->
                Tab(tab, index == tabs.selected, labelSize, Modifier.width(fit.tabWidth).fillMaxHeight())
            }
        }
    }
}

/** The pill behind the current tab, [position] tabs from the row's start. */
@Composable
private fun Modifier.slidingPill(
    position: State<Float>,
    tabWidth: Dp,
): Modifier {
    val fill = OtusColors.selectedFill
    val pill = SmoothCornerShape(ActionBarTokens.radius - ActionBarTokens.tabPadding)
    return drawBehind {
        val width = tabWidth.roundToPx().toFloat()
        val along = position.value * (width + ActionBarTokens.tabSpacing.roundToPx())
        val left = if (layoutDirection == LayoutDirection.Ltr) along else size.width - width - along
        translate(left = left) {
            drawOutline(pill.createOutline(Size(width, size.height), layoutDirection, this), fill)
        }
    }
}

@Composable
private fun Tab(
    tab: UiAction,
    selected: Boolean,
    labelSize: TextUnit,
    modifier: Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    val color by animateColorAsState(
        when {
            !tab.enabled -> OtusColors.text3
            selected -> OtusColors.text1
            else -> OtusColors.text2
        },
        motionTween(MotionSpeed.Quick),
        label = "Tab color",
    )
    Column(
        modifier
            .heightIn(min = ActionBarTokens.tabHeight)
            .selectable(
                selected,
                interactions,
                indication = null,
                enabled = tab.enabled,
                role = Role.Tab,
                onClick = tab.onClick,
            ).controlPressFeedback(interactions, SmoothCornerShape(ActionBarTokens.radius - ActionBarTokens.tabPadding))
            .padding(ActionBarTokens.tabLabelInset, ActionBarTokens.tabVerticalInset),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ActionBarTokens.tabGap, Alignment.CenterVertically),
    ) {
        CompositionLocalProvider(LocalContentColor provides color) {
            Symbol(requireNotNull(tab.symbol), size = ActionBarTokens.tabSymbolSize)
        }
        FadingText(tab.label, Modifier, color, style = wholeLineStyle(labelSize, ActionBarTokens.tabLine))
    }
}
