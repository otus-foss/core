package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.shared.controls.elements.DotLabel
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.PickTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource
import kotlin.math.max

/**
 * A row across a sheet: an [icon] when it has one, the [label], and a `text2` [value] at its end,
 * such as a time. An accent check follows on the row in use, which is [checked], and a chevron on one
 * that [opens] something more. A row that [adds] something new, such as a template, is in the accent.
 * A [valueTint] puts a dot of that color before the value, such as a calendar's color before its name.
 * A value that does not fit beside the label goes under it, and fades out only where a whole line is
 * too short. A [detail] explains the label on a second line. Without [onClick] the row only says
 * something. A row that [toggles] takes its value in and out of a list, so screen readers hear whether
 * it is checked either way. [last] ends the row with a control of its own, such as a drag handle.
 */
@Composable
public fun SheetRow(
    icon: DrawableResource?,
    label: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    value: String? = null,
    opens: Boolean = false,
    checked: Boolean = false,
    adds: Boolean = false,
    valueTint: Color? = null,
    detail: String? = null,
    toggles: Boolean = false,
    last: (@Composable () -> Unit)? = null,
) {
    val color = if (adds) OtusColors.accentLight else OtusColors.text1
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = if (detail == null) PickTokens.rowHeight else SheetTokens.rowHeight)
            .semantics(mergeDescendants = onClick == null) {
                when {
                    toggles -> toggleableState = ToggleableState(checked)
                    checked -> selected = true
                }
            }.clickableWhenSet(onClick)
            .padding(
                start = SheetTokens.inset,
                end = if (last == null) SheetTokens.inset else SheetTokens.headerIconInset,
            ),
        horizontalArrangement = Arrangement.spacedBy(SettingTokens.rowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) RowSymbol(icon, color, SettingTokens.iconSize)
        if (value == null) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SettingTokens.textGap)) {
                RowLabel(label, color, adds)
                if (detail != null) RowDetail(detail)
            }
        } else {
            LabelAndValue({ RowLabel(label, color, adds) }, { RowValue(value, valueTint) }, Modifier.weight(1f))
        }
        if (checked || last != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (checked) RowSymbol(Res.drawable.symbol_check, OtusColors.accentLight, Sizes.iconSize)
                last?.invoke()
            }
        }
        if (opens) {
            RowSymbol(
                Res.drawable.symbol_chevron_right,
                OtusColors.text2,
                SettingTokens.chevronSize,
                mirrored = true,
            )
        }
    }
}

@Composable
private fun RowLabel(
    label: String,
    color: Color,
    strong: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        label,
        modifier,
        style = panelTextStyle(),
        color = color,
        fontWeight = if (strong) FontWeight.SemiBold else null,
    )
}

@Composable
private fun RowDetail(text: String) {
    Text(
        text,
        color = OtusColors.text2,
        fontSize = SettingTokens.descriptionSize,
        lineHeight = SettingTokens.descriptionLineHeight,
    )
}

/**
 * [label] at the start and [value] at the end. Where they do not fit on one line, the value takes a
 * line of its own under the label, and a second one when it does not fit that either, so neither a
 * word nor a date gets cut apart.
 */
@Composable
private fun LabelAndValue(
    label: @Composable () -> Unit,
    value: @Composable () -> Unit,
    modifier: Modifier,
) {
    Layout(
        content = {
            label()
            value()
        },
        modifier = modifier,
    ) { (start, end), constraints ->
        val gap = SettingTokens.rowGap.roundToPx()
        val needed = start.maxIntrinsicWidth(Constraints.Infinity) + gap + end.maxIntrinsicWidth(Constraints.Infinity)
        // Unbounded only while a parent asks for this row's natural size.
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else needed
        val name = start.measure(Constraints(maxWidth = width))
        val detail = end.measure(Constraints(maxWidth = width))
        if (needed <= width) {
            val height = max(name.height, detail.height)
            layout(width, height) {
                name.placeRelative(0, Alignment.CenterVertically.align(name.height, height))
                detail.placeRelative(width - detail.width, Alignment.CenterVertically.align(detail.height, height))
            }
        } else {
            val inset = SheetTokens.rowPadding.roundToPx()
            layout(width, inset + name.height + detail.height + inset) {
                name.placeRelative(0, inset)
                detail.placeRelative(0, inset + name.height)
            }
        }
    }
}

@Composable
private fun RowValue(
    value: String,
    tint: Color?,
) {
    val name =
        @Composable { FadingText(value, Modifier, OtusColors.text2, SettingTokens.descriptionSize, maxLines = 2) }
    if (tint == null) name() else DotLabel(tint, content = name)
}

private fun Modifier.clickableWhenSet(onClick: (() -> Unit)?): Modifier =
    if (onClick == null) this else clickable(role = Role.Button, onClick = onClick)

@Composable
private fun RowSymbol(
    icon: DrawableResource,
    color: Color,
    size: Dp,
    mirrored: Boolean = false,
) {
    CompositionLocalProvider(LocalContentColor provides color) { Symbol(icon, mirrorInRtl = mirrored, size = size) }
}

/**
 * A row across a sheet for something saved: its [title] over [preview], the start of what it
 * holds, each on one line that fades out where it does not fit.
 */
@Composable
public fun PreviewRow(
    title: String,
    preview: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .heightIn(min = SheetTokens.previewRowHeight)
            .clickable(role = Role.Button, onClick = onClick)
            .sheetInset(),
        verticalArrangement = Arrangement.spacedBy(SettingTokens.textGap, Alignment.CenterVertically),
    ) {
        FadingText(
            title,
            Modifier.fillMaxWidth(),
            OtusColors.text1,
            SettingTokens.titleSize,
            lineHeight = SettingTokens.titleLineHeight,
        )
        FadingText(
            preview,
            Modifier.fillMaxWidth(),
            OtusColors.text2,
            SettingTokens.descriptionSize,
            lineHeight = SettingTokens.descriptionLineHeight,
        )
    }
}
