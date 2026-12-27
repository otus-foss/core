package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.mail.compose.elements.RichText
import com.otusfoss.core.designsystem.mail.compose.elements.TextFormat
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_send
import com.otusfoss.core.designsystem.shared.actionbar.components.LocalBarParts
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.panels.components.scrollFade
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.editing.ComposeTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * The row docked above the keyboard while formatted [text] is being written. [leading], such as
 * Attach, stays put at the start. A button for each [TextFormat] follows; these scroll sideways and
 * fade at both ends when they do not fit. While words are selected, [leading] and the list buttons
 * step aside. Link runs [onLink] so the caller can ask for an address, or removes the link at the
 * cursor. [trailing], such as a [CompactSendButton], sits beside the row. Inside a
 * [BarMorph][com.otusfoss.core.designsystem.shared.actionbar.components.BarMorph], the row and [trailing]
 * move into the other bar's parts.
 */
@Composable
public fun FormattingBar(
    text: RichText,
    onLink: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val parts = LocalBarParts.current
    Row(
        modifier.fillMaxWidth().height(ActionBarTokens.height),
        horizontalArrangement = Arrangement.spacedBy(ComposeTokens.formatBarGap),
    ) {
        FormattingRow(
            text,
            onLink,
            leading,
            parts.group.weight(1f).raisedSurface(SmoothCornerShape(ActionBarTokens.radius)),
        )
        if (trailing != null) Box(parts.primary) { trailing() }
    }
}

@Composable
private fun FormattingRow(
    text: RichText,
    onLink: () -> Unit,
    leading: (@Composable () -> Unit)?,
    modifier: Modifier,
) {
    Row(
        modifier.fillMaxHeight().padding(horizontal = ComposeTokens.formatBarInset),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val selecting by remember(text) { derivedStateOf { text.hasSelection } }
        if (leading != null) Shown(!selecting) { leading() }
        val scroll = rememberScrollState()
        val toStart = motionTween<Float>(MotionSpeed.Fast)
        LaunchedEffect(selecting) { if (selecting) scroll.animateScrollTo(0, toStart) }
        Row(
            Modifier
                .weight(1f)
                .scrollFade(scroll)
                .horizontalScroll(scroll),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val shown = TextFormat.entries.filter { !selecting || it in SELECTION_FORMATS }
            val active = TextFormat.entries.associateWith(text::isActive)
            val activeAt = { index: Int -> shown.getOrNull(index)?.let(active::getValue) == true }
            TextFormat.entries.forEach { format ->
                val index = shown.indexOf(format)
                Shown(index >= 0) {
                    FormatCell(
                        format.label,
                        format.symbol,
                        active.getValue(format),
                        onClick = { text.applyFormat(format, onLink) },
                        joinsStart = activeAt(index) && activeAt(index - 1),
                        joinsEnd = activeAt(index) && activeAt(index + 1),
                    )
                }
            }
        }
    }
}

/** The formats that change selected words; lists work on whole lines either way. */
private val SELECTION_FORMATS = setOf(TextFormat.Bold, TextFormat.Italic, TextFormat.Link, TextFormat.Clear)

/** [content] that grows in and fades in when [visible], and shrinks away when not. */
@Composable
private fun RowScope.Shown(
    visible: Boolean,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible,
        enter =
            fadeIn(motionTween(MotionSpeed.Fast, MotionCurve.Enter)) +
                expandHorizontally(motionTween(MotionSpeed.Fast, MotionCurve.Enter)),
        exit =
            fadeOut(motionTween(MotionSpeed.Fast, MotionCurve.Exit)) +
                shrinkHorizontally(motionTween(MotionSpeed.Fast, MotionCurve.Exit)),
    ) { content() }
}

/** Toggles [format], except that adding a link runs [onLink] so the caller can ask for an address. */
internal fun RichText.applyFormat(
    format: TextFormat,
    onLink: () -> Unit,
) {
    if (format == TextFormat.Link && !isActive(format)) onLink() else toggle(format)
}

/**
 * The Send at the end of a [FormattingBar]: the [icon], the send symbol by default, on the accent.
 * It is a circle as tall as the row.
 */
@Composable
public fun CompactSendButton(
    description: String,
    onClick: () -> Unit,
    enabled: Boolean,
    icon: DrawableResource = Res.drawable.symbol_send,
) {
    val interactions = remember { MutableInteractionSource() }
    val shape = CircleShape
    Box(
        Modifier
            .fillMaxHeight()
            .aspectRatio(1f)
            .semantics { contentDescription = description }
            .clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            Modifier.fillMaxSize().controlPressFeedback(interactions, shape),
            shape = shape,
            color = if (enabled) OtusColors.accentDark else OtusColors.bgDark,
            contentColor = if (enabled) OtusColors.onAccent else OtusColors.text3,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Symbol(icon, mirrorInRtl = true, size = ActionBarTokens.symbolSize)
            }
        }
    }
}
