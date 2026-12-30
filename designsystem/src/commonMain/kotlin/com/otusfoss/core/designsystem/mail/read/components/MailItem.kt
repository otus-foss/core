package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.components.StripChevron
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * The one thing about a mail that matters most, such as a parcel or a code: an [icon], a [title] over
 * a short [detail], and at its end an [action], or a chevron while [open] says it has more above it,
 * in a [MailItemPart].
 * Text that does not fit fades out. Before that, a [whole] item, such as a code or a day, moves its
 * button under the text, and gives the title and the detail a second row. A [quiet] item is over, such
 * as an expired code, so its symbol and title step back. Tapping the item runs [onClick], which screen
 * readers announce as [onClickLabel]; they also hear when the title changes.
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
        { detail?.let { ItemText(it, maxLines = itemRows(whole)) } },
        modifier,
        action,
        open,
        whole,
        quiet,
        onClickLabel,
        onClick,
    )

/** A [MailItem] with any content as its [detail]. */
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
                ItemTitle(title, titleColor, itemRows(whole))
                detail()
            }
        },
        end = { if (open == null) ItemButton(action) else StripChevron(up = !open) },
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

/** How many rows the title and the detail of an item can each take before they fade out. */
private fun itemRows(whole: Boolean): Int = if (whole) 2 else 1

private fun Modifier.itemClick(
    label: String?,
    onClick: (() -> Unit)?,
): Modifier = if (onClick == null) this else clickable(onClickLabel = label, role = Role.Button, onClick = onClick)

/** Plain text in a [MailItemPart], lined up with the item's title. */
@Composable
public fun MailItemText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        modifier.fillMaxWidth().padding(start = itemTextStart, end = ReadTokens.itemEnd, top = ReadTokens.itemStart),
        color = OtusColors.text2,
        style = panelTextStyle(),
        fontSize = ReadTokens.lineTextSize,
        lineHeight = ReadTokens.lineTextLineHeight,
    )
}

/** Where the title of a [MailItem] starts, for the text in its [MailItemPart]. */
internal val itemTextStart = ReadTokens.itemStart + ReadTokens.itemIconSize + ReadTokens.itemGap
