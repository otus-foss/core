package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Transition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.RollingWords
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.controls.elements.textEnterSpec
import com.otusfoss.core.designsystem.shared.controls.elements.textExitSpec
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import kotlin.math.roundToInt

/**
 * The primary action in its shell. The shell is one button in both states, so its description
 * names the context too. The action's end edge and icon stay put while its width animates. A bar
 * that appears over another moves in from it; see [BarEntry]. Any other bar that appears with a
 * context starts full and collapses into it, like one whose context arrives later. When the primary
 * changes, its icon and label swap inside the shell; see [rememberFrontBar]. With [iconOnly], the
 * action also collapses to its icon, such as beside tabs that need the room.
 */
@Composable
internal fun PrimaryShell(
    primary: BarAction,
    context: BarContext?,
    front: FrontBar,
    entry: BarEntry,
    modifier: Modifier = Modifier,
    iconOnly: Boolean = false,
) {
    val shape = SmoothCornerShape(ActionBarTokens.radius)
    val menu = rememberBarMenu()
    val shown = entry.shownContext(context, primary.action.label)
    // Beside tabs the icon is the bar's resting shape, so it starts there instead of collapsing.
    val animation = rememberCollapse(context != null || iconOnly, startsCollapsed = iconOnly || entry.movesIn)
    val progress = { entry.blend(animation.value) { it.progress } }
    // A bar that rests on its icon stays collapsed, so the context of the bar before it leaves with the move.
    val contextProgress = { if (iconOnly && context == null) entry.blend(0f) { it.progress } else progress() }
    val fadeStart = ActionBarTokens.CONTEXT_FADE_START
    Box(
        modifier
            .heightIn(min = ActionBarTokens.height)
            .background(OtusColors.bgDark, shape)
            .primaryButton(primary, context, menu, shape),
    ) {
        // Drawn before the action, so the action's accent border covers it where the two meet.
        Box(Modifier.matchParentSize().strokeBorder(Sizes.borderWidth, OtusColors.strokeBgDark, shape))
        CompositionLocalProvider(
            LocalContentColor provides if (primary.action.enabled) OtusColors.text1 else OtusColors.text3,
        ) {
            if (shown != null) {
                ContextContent(
                    shown.title,
                    shown.context,
                    if (primary.action.enabled) OtusColors.text2 else OtusColors.text3,
                    Modifier
                        .align(Alignment.CenterStart)
                        .graphicsLayer { alpha = ((contextProgress() - fadeStart) / (1f - fadeStart)).coerceIn(0f, 1f) }
                        .heightFollowing(contextProgress)
                        .padding(
                            start = ActionBarTokens.contextInset,
                            end = ActionBarTokens.collapsedActionWidth + ActionBarTokens.tokenGap,
                        ),
                )
            }
            Action(
                primary,
                front.face,
                shape,
                Modifier.matchParentSize().collapsingWidth(entry, progress, contextProgress, animation::value),
            )
            PrimaryLabel(front.face, Modifier.align(Alignment.CenterStart)) { 1f - progress() / fadeStart }
        }
        menu.Menu(primary.menu, end = true)
        if (context != null && context.choices.isNotEmpty()) ContextChoices(context, Modifier.matchParentSize())
    }
}

/**
 * A button over the context, apart from the action at the shell's end, that opens the context's
 * choices in a menu lined up with the shell's start.
 */
@Composable
private fun ContextChoices(
    context: BarContext,
    modifier: Modifier,
) {
    val menu = rememberBarMenu()
    val interactions = remember { MutableInteractionSource() }
    val shape = SmoothCornerShape(ActionBarTokens.radius)
    Box(modifier.padding(end = ActionBarTokens.collapsedActionWidth)) {
        Box(
            Modifier
                .matchParentSize()
                .clickable(interactions, indication = null, role = Role.Button, onClick = menu.click(context.choices))
                .semantics { contentDescription = context.description }
                .controlPressFeedback(interactions, shape),
        )
        menu.Menu(context.choices)
    }
}

/** The primary's label while there is no context, faded to [alpha]; a new count rolls in. */
@Composable
private fun PrimaryLabel(
    face: Transition<PrimaryFace>,
    modifier: Modifier,
    alpha: () -> Float,
) {
    face.Swapping(
        modifier
            .padding(start = ActionBarTokens.labelInset, end = ActionBarTokens.collapsedActionWidth)
            .graphicsLayer { this.alpha = alpha().coerceIn(0f, 1f) }
            .clearAndSetSemantics {},
        contentAlignment = Alignment.CenterStart,
    ) {
        RollingWords(
            it.label,
            style =
                TextStyle(
                    color = LocalContentColor.current,
                    fontSize = ActionBarTokens.titleSize,
                    lineHeight = ActionBarTokens.titleLineHeight,
                    fontWeight = FontWeight.SemiBold,
                ),
        )
    }
}

/**
 * How far the action has collapsed toward [collapsed]. With [startsCollapsed] it begins there if
 * it should be collapsed, such as a bar moving in from another, since the move itself narrows the
 * action. Expanding retraces the collapse, so a context leaves the way it arrived.
 */
@Composable
private fun rememberCollapse(
    collapsed: Boolean,
    startsCollapsed: Boolean,
): Animatable<Float, AnimationVector1D> {
    val animation = remember { Animatable(if (startsCollapsed && collapsed) 1f else 0f) }
    val collapse = motionTween<Float>(MotionSpeed.Fast)
    val expand = motionTween<Float>(MotionSpeed.Fast, MotionCurve.Reverse)
    LaunchedEffect(collapsed) { animation.animateTo(if (collapsed) 1f else 0f, if (collapsed) collapse else expand) }
    return animation
}

/** The filled action, at the shell's end; [modifier] sets its width. */
@Composable
private fun Action(
    primary: BarAction,
    face: Transition<PrimaryFace>,
    shape: SmoothCornerShape,
    modifier: Modifier,
) {
    Box(modifier) {
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .fillMaxWidth()
                .background(if (primary.action.enabled) OtusColors.accentDark else OtusColors.bgDark, shape)
                // A disabled action loses its accent entirely, so it reads as part of the shell.
                .strokeBorder(
                    Sizes.borderWidth,
                    if (primary.action.enabled) OtusColors.accentRegular else OtusColors.strokeBgDark,
                    shape,
                ),
        ) {
            Box(
                Modifier.align(Alignment.CenterEnd).width(ActionBarTokens.collapsedActionWidth).fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) { face.Swapping { Symbol(it.symbol, size = ActionBarTokens.symbolSize) } }
        }
    }
}

/**
 * Measures the action [collapse] of the way from the full shell to its collapsed width, blended
 * from where [entry] started, and places it at the shell's end. [progress] is the shown collapse, and
 * [contextProgress] how far the context shows.
 */
private fun Modifier.collapsingWidth(
    entry: BarEntry,
    progress: () -> Float,
    contextProgress: () -> Float,
    collapse: () -> Float,
): Modifier =
    layout { measurable, constraints ->
        val full = constraints.maxWidth
        val collapsed = ActionBarTokens.collapsedActionWidth.roundToPx().coerceAtMost(full)
        val own = full + (collapsed - full) * collapse()
        val width = entry.blend(own) { it.actionWidth.toFloat() }.roundToInt().coerceIn(0, full)
        entry.record(full, width, progress(), contextShows = contextProgress() > 0f)
        val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
        layout(full, placeable.height) { placeable.placeRelative(full - width, 0) }
    }

/**
 * Takes [progress] of its height, around its middle. At large text a context makes the shell higher,
 * so the shell grows as the context comes, and one that has left no longer counts.
 */
private fun Modifier.heightFollowing(progress: () -> Float): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val height = (placeable.height * progress()).roundToInt()
        layout(placeable.width, height) { placeable.place(0, (height - placeable.height) / 2) }
    }

@Composable
private fun ContextContent(
    title: String,
    context: BarContext,
    subtitleColor: Color,
    modifier: Modifier,
) {
    Row(
        modifier.clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(ActionBarTokens.tokenGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val motionScale = LocalMotionScale.current
        AnimatedContent(
            context.token,
            contentKey = { it.key },
            transitionSpec = { crossfade(motionScale) },
            label = "Bar token",
        ) { BarTokenView(it) }
        Column {
            val lead = context.lead
            if (lead == null) {
                FadingText(title, ActionBarTokens.titleSize, FontWeight.SemiBold, LocalContentColor.current)
                FadingText(context.subtitle, ActionBarTokens.subtitleSize, FontWeight.Normal, subtitleColor)
            } else {
                FadingText(lead, ActionBarTokens.subtitleSize, FontWeight.Normal, subtitleColor)
                FadingText(context.subtitle, ActionBarTokens.titleSize, FontWeight.Normal, LocalContentColor.current)
            }
        }
    }
}

/** Crossfades between texts with the [com.otusfoss.core.designsystem.shared.controls.elements.AnimatedText] timings. */
@Composable
private fun FadingText(
    text: String,
    size: TextUnit,
    weight: FontWeight,
    color: Color,
) {
    val motionScale = LocalMotionScale.current
    AnimatedContent(text, transitionSpec = { crossfade(motionScale) }, label = "Bar text") {
        Text(it, color = color, fontSize = size, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private fun crossfade(motionScale: Float) =
    fadeIn(textEnterSpec(motionScale)) togetherWith fadeOut(textExitSpec(motionScale))
