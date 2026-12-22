package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.shared.controls.elements.DotLabel
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource
import kotlin.math.max

/**
 * [rows] on one `bgRegular` card with rounded corners, a `bgLight` line between each two. A
 * [raised] group sits on a page instead of a sheet, so it takes `bgDark` with a `strokeBgDark` outline.
 */
@Composable
public fun RowGroup(
    rows: List<@Composable () -> Unit>,
    modifier: Modifier = Modifier,
    raised: Boolean = false,
) {
    val shape = SmoothCornerShape(SheetTokens.rowRadius)
    val line = if (raised) OtusColors.strokeBgDark else OtusColors.bgLight
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (raised) OtusColors.bgDark else OtusColors.bgRegular)
            .raisedOutline(raised, shape),
    ) {
        rows.forEachIndexed { index, row ->
            if (index > 0) Box(Modifier.fillMaxWidth().height(Sizes.borderWidth).background(line))
            row()
        }
    }
}

/**
 * A row of a [RowGroup]: an [icon] when it has one, the [label], and a `text2` [value] at its end,
 * such as a time. A check follows on the row in use, which is [checked], and a chevron on one that
 * [opens] something more. A [valueTint] puts a dot of that color before the value, such as a
 * calendar's color before its name. A value too long for the row fades out.
 */
@Composable
public fun GroupRow(
    icon: DrawableResource?,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    opens: Boolean = false,
    checked: Boolean = false,
    valueTint: Color? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = SheetTokens.rowHeight)
            .semantics { if (checked) selected = true }
            .clickable(role = Role.Button, onClick = onClick)
            .sheetInset(),
        horizontalArrangement = Arrangement.spacedBy(SheetTokens.inset),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Symbol(icon)
        if (value == null) {
            Text(label, Modifier.weight(1f), style = panelTextStyle())
        } else {
            LabelAndValue(label, value, valueTint, Modifier.weight(1f))
        }
        if (checked) Symbol(Res.drawable.symbol_check)
        if (opens) {
            CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true)
            }
        }
    }
}

/**
 * [label] at the start and [value] at the end. Where both do not fit, the label wraps beside the
 * value, which fades only once it would take more than [SheetTokens.VALUE_SHARE] of the room.
 */
@Composable
private fun LabelAndValue(
    label: String,
    value: String,
    valueTint: Color?,
    modifier: Modifier,
) {
    Layout(
        content = {
            Text(label, style = panelTextStyle())
            RowValue(value, valueTint)
        },
        modifier = modifier,
    ) { (start, end), constraints ->
        val gap = SheetTokens.inset.roundToPx()
        val labelWidth = start.maxIntrinsicWidth(constraints.maxHeight)
        // Unbounded only while a parent asks for this row's natural size.
        val width =
            if (constraints.hasBoundedWidth) {
                constraints.maxWidth
            } else {
                labelWidth + gap + end.maxIntrinsicWidth(constraints.maxHeight)
            }
        val room = (width - gap).coerceAtLeast(0)
        val valueRoom = max(room - labelWidth, (room * SheetTokens.VALUE_SHARE).toInt())
        val placedValue = end.measure(Constraints(maxWidth = valueRoom))
        val placedLabel = start.measure(Constraints.fixedWidth(room - placedValue.width))
        val height = max(placedLabel.height, placedValue.height)
        layout(width, height) {
            placedLabel.placeRelative(0, Alignment.CenterVertically.align(placedLabel.height, height))
            placedValue.placeRelative(
                width - placedValue.width,
                Alignment.CenterVertically.align(placedValue.height, height),
            )
        }
    }
}

@Composable
private fun RowValue(
    value: String,
    tint: Color?,
) {
    val name = @Composable { FadingText(value, Modifier, OtusColors.text2, TypeScale.body) }
    if (tint == null) name() else DotLabel(tint, content = name)
}

private fun Modifier.raisedOutline(
    raised: Boolean,
    shape: Shape,
): Modifier = if (raised) strokeBorder(Sizes.borderWidth, OtusColors.strokeBgDark, shape) else this
