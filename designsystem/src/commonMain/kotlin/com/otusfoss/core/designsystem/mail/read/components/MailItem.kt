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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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
 * Text that does not fit fades out, except while the item is [open], which shows it whole. Before
 * that, a [whole] item, such as a code or a day, moves its button under the text, and gives the
 * title and the detail a second row. A [quiet] item is over, such as an expired code, so its symbol
 * and title step back. Tapping the item runs [onClick], which screen readers announce as
 * [onClickLabel]; they also hear when the title changes.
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
): Unit =
    MailItem(
        icon,
        title,
        { detail?.let { ItemText(it, maxLines = itemRows(whole, open == true)) } },
        modifier,
        action,
        open,
        whole,
        quiet,
        onClickLabel,
        onClick,
    )

/**
 * A [MailItem] with any content as its [detail]. An [unfolded] one shows its text whole, also where an
 * [action] stands in the chevron's place.
 */
@Composable
internal fun MailItem(
    icon: DrawableResource,
    title: String,
    detail: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    action: UiAction? = null,
    open: Boolean? = null,
    whole: Boolean = false,
    quiet: Boolean = false,
    onClickLabel: String? = null,
    onClick: (() -> Unit)? = null,
    unfolded: Boolean = open == true,
) {
    val calm by animateFloatAsState(if (quiet) 1f else 0f, motionTween())
    val titleColor = lerp(OtusColors.text1, OtusColors.text3, calm)
    ItemParts(
        symbol = {
            CompositionLocalProvider(LocalContentColor provides titleColor) {
                Symbol(icon, size = ReadTokens.itemIconSize)
            }
        },
        words = {
            Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                ItemTitle(title, titleColor, itemRows(whole, unfolded))
                detail()
            }
        },
        end = { if (open == null) ItemButton(action) else StripChevron(up = open) },
        endGap = if (action == null) ReadTokens.itemGap else ReadTokens.itemButtonGap,
        whole,
        unfolded,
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

/** How many rows the title and the detail of an item can each take before they fade out. */
private fun itemRows(
    whole: Boolean,
    open: Boolean,
): Int =
    when {
        open -> Int.MAX_VALUE
        whole -> 2
        else -> 1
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
