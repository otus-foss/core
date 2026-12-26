package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.rows.components.RowDensity
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusAlpha
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.MenuTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.PickTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/**
 * A choice in a list, sheet, or menu: an optional [leading] avatar or icon, the one-line [title], a
 * smaller one-line `text2` [subtitle], and the [mark]. A null [onClick] shows the row disabled. A
 * [RowDensity.Compact] row is one touch target tall; a regular one takes the height its mark's
 * style asks for.
 */
@Composable
public fun PickRow(
    title: String,
    subtitle: String?,
    mark: PickMark,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    density: RowDensity = RowDensity.Regular,
    leading: (@Composable () -> Unit)? = null,
) {
    val height = if (density == RowDensity.Compact) Sizes.touchTarget else mark.style.rowHeight(subtitle != null)
    val padding = if (density == RowDensity.Regular) mark.style.verticalPadding else Spacing.iconGap
    PickRowFrame(mark, onClick, modifier.heightIn(min = height), leading, verticalPadding = padding) {
        PickRowText(title, subtitle, density)
    }
}

/**
 * A person to pick: the [avatar], the [name], and a one-line `text2` [address] at the end when it
 * adds to the name.
 */
@Composable
public fun PersonPickRow(
    name: String,
    address: String?,
    mark: PickMark,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    avatar: @Composable () -> Unit,
) {
    PickRowFrame(
        mark,
        onClick,
        modifier.heightIn(min = mark.style.rowHeight(hasSubtitle = false)),
        avatar,
        trailing = address?.let { { PickDetail(it) } },
    ) { PickRowText(name, subtitle = null, RowDensity.Compact) }
}

/**
 * The [title] and smaller `text2` [subtitle] of a [PickRow]. A [RowDensity.Regular] row wraps its
 * subtitle, which can explain a choice in a few sentences; a compact one keeps it to a line.
 */
@Composable
private fun PickRowText(
    title: String,
    subtitle: String?,
    density: RowDensity,
) {
    FadingText(title, Modifier, lineHeight = EntryTokens.titleLineHeight)
    if (subtitle != null) {
        val lines = if (density == RowDensity.Compact) 1 else Int.MAX_VALUE
        FadingText(
            subtitle,
            Modifier.padding(top = EntryTokens.gap),
            OtusColors.text2,
            SheetTokens.detailSize,
            lineHeight = EntryTokens.detailLineHeight,
            maxLines = lines,
        )
    }
}

@Composable
private fun PickDetail(text: String) {
    FadingText(text, Modifier.widthIn(max = MenuTokens.detailMaxWidth), OtusColors.text2, SheetTokens.detailSize)
}

/**
 * The frame of a [PickRow] for rows whose text is not a plain title: the [leading] slot, the
 * [content] column, an optional [trailing] slot, and the [mark] at the end. [modifier] sets the
 * row's least height, and [verticalPadding] keeps a tall row's text off its edges.
 */
@Composable
internal fun PickRowFrame(
    mark: PickMark,
    onClick: (() -> Unit)?,
    modifier: Modifier,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)? = null,
    verticalPadding: Dp = Spacing.iconGap,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val card = mark.style == PickStyle.Card
    val fill = if (card) CardFill else LocalPickRowFill.current
    Row(
        modifier
            .fillMaxWidth()
            .pick(mark, onClick, interactions)
            .alpha(if (onClick != null) 1f else OtusAlpha.DISABLED)
            .pickRowFill(fill, selectionFill(mark), interactions)
            .padding(horizontal = if (card) SheetTokens.gap else SheetTokens.inset - fill.inset)
            .padding(vertical = verticalPadding - fill.gap),
        horizontalArrangement = Arrangement.spacedBy(mark.style.leadingGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalOnSelectedFill provides mark.fillsRow) {
            leading?.invoke()
            Column(Modifier.weight(1f), content = content)
            trailing?.invoke()
            PickMarkView(mark)
        }
    }
}

private fun Modifier.pick(
    mark: PickMark,
    onClick: (() -> Unit)?,
    interactions: MutableInteractionSource,
): Modifier =
    if (mark.multiple) {
        toggleable(mark.selected, interactions, indication = null, enabled = onClick != null, role = Role.Checkbox) {
            onClick?.invoke()
        }
    } else {
        selectable(mark.selected, interactions, indication = null, enabled = onClick != null, role = Role.RadioButton) {
            onClick?.invoke()
        }
    }

/**
 * Where a row's fill and press feedback lie: in [shape], [inset] from the row's sides and [gap] from its
 * top and bottom, so the fills of two rows never touch.
 */
internal class PickRowFill(
    val shape: Shape,
    val inset: Dp = 0.dp,
    val gap: Dp = 0.dp,
)

private val RowFill = PickRowFill(SmoothCornerShape(SheetTokens.rowRadius), PageTokens.pageInset, PickTokens.fillGap)
private val CardFill = PickRowFill(SmoothCornerShape(SheetTokens.rowRadius))

/** The fill of rows as wide as their sheet, unless they stand in a [Dropdown], which sets its own. */
internal val LocalPickRowFill = staticCompositionLocalOf { RowFill }

/** Draws [color] and the press feedback of [interactions] where [fill] lies. */
@Composable
internal fun Modifier.pickRowFill(
    fill: PickRowFill,
    color: Color,
    interactions: MutableInteractionSource,
): Modifier =
    padding(horizontal = fill.inset, vertical = fill.gap)
        .clip(fill.shape)
        .background(color)
        .controlPressFeedback(interactions, fill.shape)

/** Whether the selected row turns gray, rather than only showing a check. */
private val PickMark.fillsRow: Boolean
    get() = selected && (style == PickStyle.Card || style == PickStyle.Fill)

/** The row's fill for [mark], easing to the new one when the choice moves. */
@Composable
private fun selectionFill(mark: PickMark): Color {
    val target =
        when {
            mark.fillsRow -> OtusColors.selectedFill
            mark.style == PickStyle.Card -> OtusColors.bgDark
            else -> Color.Transparent
        }
    return animateColorAsState(target, motionTween(MotionSpeed.Fast)).value
}

/** A row's least height for its style: a [PickStyle.Card] row is a touch target tall until it has a subtitle. */
internal fun PickStyle.rowHeight(hasSubtitle: Boolean): Dp =
    when (this) {
        PickStyle.Check -> PickTokens.optionHeight
        PickStyle.CheckCircle, PickStyle.Fill -> PickTokens.rowHeight
        PickStyle.Card -> if (hasSubtitle) SheetTokens.rowHeight else Sizes.touchTarget
    }

/** Above and below a regular row's content: with an avatar, or a second line, a row that fills is taller. */
private val PickStyle.verticalPadding: Dp
    get() = if (this == PickStyle.Fill) PickTokens.verticalPadding else Spacing.iconGap

private val PickStyle.leadingGap: Dp
    get() =
        when (this) {
            PickStyle.Check -> SettingTokens.rowGap
            PickStyle.CheckCircle, PickStyle.Fill -> PickTokens.leadingGap
            PickStyle.Card -> SheetTokens.gap
        }
