package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.components.StripChevron
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.darkSurface
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource
import kotlin.math.roundToInt

/** The one surface above a mail's text for what belongs to the mail, a [ContextLine] each. */
@Composable
public fun ContextLines(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = SmoothCornerShape(ReadTokens.lineRadius)
    // The clip keeps a pressed line's highlight inside the round corners.
    Column(modifier.fillMaxWidth().clip(shape).darkSurface(shape), content = content)
}

/**
 * One line about a mail: an [icon], a [title], and at its end a short [detail] and an [action], such
 * as "Images blocked for privacy" with Show, or a chevron for [open], for a line that has more under
 * it. Text that does not fit fades out. Of a [wholeTitle], such as a code or a day, nothing fades
 * while the detail can go under it. A [quiet] line is for something that is over, such as an expired
 * code: its symbol and title step back. Tapping the line runs [onClick], which screen readers
 * announce as [onClickLabel].
 *
 * The line and its button change in place. A press runs only the action it began on, and an action
 * that took another's place takes none for the time of a double tap, so a finger held across the
 * change or a quick second tap never runs what was not there to see.
 */
@Composable
public fun ContextLine(
    icon: DrawableResource,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    action: UiAction? = null,
    open: Boolean? = null,
    wholeTitle: Boolean = false,
    quiet: Boolean = false,
    onClickLabel: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val calm by animateFloatAsState(if (quiet) 1f else 0f, motionTween())
    // Someone who picked a larger text size gets a second row of text before anything fades out.
    val rows = if (wholeTitle && LocalDensity.current.fontScale > 1f) 2 else 1
    LineParts(
        symbol = {
            val color = lerp(OtusColors.text2, OtusColors.text3, calm)
            CompositionLocalProvider(LocalContentColor provides color) { Symbol(icon) }
        },
        title = { LineText(title, lerp(OtusColors.text1, OtusColors.text3, calm), FontWeight.SemiBold, rows) },
        detail = { if (detail != null) LineText(detail, OtusColors.text2, FontWeight.Normal, rows) },
        end =
            if (open == null) {
                LineEnd(button = true, leaving = action == null) { LineButton(action) }
            } else {
                LineEnd(button = false) { StripChevron(up = open) }
            },
        wholeTitle = wholeTitle,
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    if (onClick == null) {
                        Modifier
                    } else {
                        Modifier.clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
                    },
                ).heightIn(min = ReadTokens.lineHeight)
                .padding(start = ReadTokens.lineStart),
    )
}

@Composable
private fun LineText(
    text: String,
    color: Color,
    weight: FontWeight,
    rows: Int,
) {
    val height = ReadTokens.lineTextHeight
    FadingText(text, Modifier, color, ReadTokens.lineTextSize, weight, lineHeight = height, maxLines = rows)
}

/** Plain text under an opened [ContextLine], lined up with its title. */
@Composable
public fun ContextLineText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        modifier.fillMaxWidth().padding(start = lineTextStart, end = ReadTokens.lineStart, bottom = Spacing.l),
        color = OtusColors.text2,
        style = panelTextStyle(),
        fontSize = ReadTokens.lineTextSize,
    )
}

/**
 * A line grown over the page, on a surface of its own where the page's line is, so the page behind
 * can dim. [content] grows down from under the [line] as [progress] goes from 0 to 1, and pushes the
 * [footer] ahead of it.
 */
@Composable
public fun GrownLine(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    line: @Composable () -> Unit,
    footer: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    ContextLines(modifier) {
        line()
        Box(Modifier.weight(1f, fill = false).growing(progress)) { content() }
        footer()
    }
}

/** Shows the top [progress] of the content, which keeps its full height behind the cut. */
private fun Modifier.growing(progress: () -> Float): Modifier =
    clipToBounds()
        .layout { measurable, constraints ->
            val full = measurable.measure(constraints)
            layout(full.width, (full.height * progress()).roundToInt()) { full.place(0, 0) }
        }.graphicsLayer { alpha = progress() }

/** The text under an opened [ContextLine] lines up with its title. */
internal val lineTextStart = ReadTokens.lineStart + Sizes.iconSize + ReadTokens.lineGap
