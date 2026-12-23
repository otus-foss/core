package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.components.StripChevron
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource
import kotlin.math.max
import kotlin.math.roundToInt

/** The card above a mail's text, for its one [MailItem] or its open list of files. */
@Composable
public fun MailCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = SmoothCornerShape(ReadTokens.itemRadius)
    // The clip keeps a pressed row's highlight inside the round corners.
    Column(modifier.fillMaxWidth().clip(shape).raisedSurface(shape), content = content)
}

/**
 * The one thing about a mail that matters most, such as a parcel or a code: an [icon], a [title] over
 * a short [detail], and at its end an [action], or a chevron while [open] says it has more under it.
 * Text that does not fit fades out. Before that, a [whole] item, such as a code or a day, moves its
 * button under the text, and gives the title and the detail a second row. A [quiet] item is over, such as an expired code, so its symbol and
 * title step back. Tapping the item runs [onClick], which screen readers announce as [onClickLabel];
 * they also hear when the title changes.
 *
 * The button changes in place. A press runs only the action it began on, and an action that took
 * another's place takes none for the time of a double tap, so a finger held across the change or a
 * quick second tap never runs what was not there to see.
 */
@Composable
public fun MailItem(
    icon: DrawableResource,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    action: UiAction? = null,
    open: Boolean? = null,
    whole: Boolean = false,
    quiet: Boolean = false,
    onClickLabel: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val calm by animateFloatAsState(if (quiet) 1f else 0f, motionTween())
    val titleColor = lerp(OtusColors.text1, OtusColors.text3, calm)
    val rows = if (whole) 2 else 1
    ItemParts(
        symbol = {
            CompositionLocalProvider(LocalContentColor provides titleColor) {
                Symbol(icon, size = ReadTokens.itemIconSize)
            }
        },
        words = {
            Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                ItemTitle(title, titleColor, rows)
                if (detail != null) ItemText(detail, maxLines = rows)
            }
        },
        end = { if (open == null) ItemButton(action) else StripChevron(up = open) },
        endGap = if (action == null) ReadTokens.itemGap else ReadTokens.itemButtonGap,
        whole,
        modifier
            .fillMaxWidth()
            .itemClick(onClickLabel, onClick)
            .animateContentSize(motionTween())
            .padding(
                start = ReadTokens.itemStart,
                end = if (action == null) ReadTokens.itemEnd else ReadTokens.itemButtonEnd,
            ),
    )
}

@Composable
private fun ItemTitle(
    title: String,
    color: Color,
    rows: Int,
) = FadingText(
    title,
    Modifier,
    color,
    ReadTokens.itemTitleSize,
    FontWeight.SemiBold,
    ReadTokens.itemTitleLineHeight,
    maxLines = rows,
)

/**
 * An item's [symbol], its [words], and what stands at its [end], [endGap] after them. Where the words of a [whole] item do
 * not fit beside the end, it takes a row of its own under them.
 */
@Composable
private fun ItemParts(
    symbol: @Composable () -> Unit,
    words: @Composable () -> Unit,
    end: @Composable () -> Unit,
    endGap: Dp,
    whole: Boolean,
    modifier: Modifier = Modifier,
) {
    Layout(listOf(symbol, words, end), modifier) { (symbols, texts, ends), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val mark = symbols.single().measure(loose)
        val tail = ends.singleOrNull()?.measure(loose)
        val start = mark.width + ReadTokens.itemGap.roundToPx()
        val full = constraints.maxWidth - start
        val beside = if (tail == null) full else full - endGap.roundToPx() - tail.width
        val under = whole && tail != null && texts.single().maxIntrinsicWidth(Constraints.Infinity) > beside
        val room = (if (under) full else beside).coerceAtLeast(0)
        val text = texts.single().measure(Constraints.fixedWidth(room))
        val row = max(text.height + ReadTokens.itemTextMargin.roundToPx() * 2, ReadTokens.itemHeight.roundToPx())
        layout(constraints.maxWidth, if (under) row + tail.height else row) {
            mark.placeRelative(0, Alignment.CenterVertically.align(mark.height, row))
            text.placeRelative(start, Alignment.CenterVertically.align(text.height, row))
            val top = if (under) row else Alignment.CenterVertically.align(tail?.height ?: 0, row)
            tail?.placeRelative(constraints.maxWidth - tail.width, top)
        }
    }
}

/** The heading of a card that grew from a word, such as "6 messages", with the chevron that folds it. */
@Composable
internal fun MailCardHeading(
    icon: DrawableResource,
    title: String,
    onClickLabel: String,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .itemClick(onClickLabel, onClick)
            .heightIn(min = ReadTokens.lineHeight)
            .padding(horizontal = ReadTokens.lineStart),
        horizontalArrangement = Arrangement.spacedBy(ReadTokens.lineGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Symbol(icon)
        FadingText(title, Modifier.weight(1f), OtusColors.text1, ReadTokens.lineTextSize, FontWeight.SemiBold)
        StripChevron(up = true)
    }
}

private fun Modifier.itemClick(
    label: String?,
    onClick: (() -> Unit)?,
): Modifier = if (onClick == null) this else clickable(onClickLabel = label, role = Role.Button, onClick = onClick)

/** Plain text under an opened [MailItem], lined up with its title. */
@Composable
public fun MailItemText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        modifier.fillMaxWidth().padding(start = itemTextStart, end = ReadTokens.itemEnd, bottom = ReadTokens.itemStart),
        color = OtusColors.text2,
        style = panelTextStyle(),
        fontSize = ReadTokens.lineTextSize,
        lineHeight = ReadTokens.lineTextLineHeight,
    )
}

/** One quiet line of a card, which fades out where it does not fit. */
@Composable
internal fun ItemText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
) = FadingText(
    text,
    modifier,
    OtusColors.text2,
    ReadTokens.lineTextSize,
    lineHeight = ReadTokens.lineTextLineHeight,
    maxLines = maxLines,
)

/**
 * A card grown over the page, so the page behind can dim. [content] grows down from under the [top]
 * as [progress] goes from 0 to 1, and pushes the [footer] ahead of it.
 */
@Composable
public fun GrownCard(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    top: @Composable () -> Unit,
    footer: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    MailCard(modifier) {
        top()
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

/** The text under an opened [MailItem] lines up with its title. */
internal val itemTextStart = ReadTokens.itemStart + ReadTokens.itemIconSize + ReadTokens.itemGap
