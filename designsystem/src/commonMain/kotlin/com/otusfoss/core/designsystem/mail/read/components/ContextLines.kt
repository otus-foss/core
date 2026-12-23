package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.components.StripChevron
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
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
 * as "Images blocked for privacy" with Show. Text that does not fit fades out. Tapping the line runs
 * [onClick], which screen readers announce as [onClickLabel]. [open] shows a chevron, for a line
 * that has more under it.
 */
@Composable
public fun ContextLine(
    icon: DrawableResource,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    action: UiAction? = null,
    open: Boolean? = null,
    onClickLabel: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val end = if (action == null) ReadTokens.lineStart else ReadTokens.lineEnd
    Row(
        modifier
            .fillMaxWidth()
            .then(
                if (onClick == null) {
                    Modifier
                } else {
                    Modifier.clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
                },
            ).heightIn(min = ReadTokens.lineHeight)
            .padding(start = ReadTokens.lineStart, end = end),
        horizontalArrangement = Arrangement.spacedBy(ReadTokens.lineGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides OtusColors.text2) { Symbol(icon) }
        FadingText(title, Modifier.weight(1f), OtusColors.text1, ReadTokens.lineTextSize, FontWeight.SemiBold)
        if (detail != null) {
            FadingText(
                detail,
                Modifier.widthIn(max = ReadTokens.lineDetailMaxWidth),
                OtusColors.text2,
                ReadTokens.lineTextSize,
            )
        }
        action?.let { StripButton(it.label, it.symbol, ReadTokens.lineButtonHeight, it.onClick) }
        if (open != null) StripChevron(up = open)
    }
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
