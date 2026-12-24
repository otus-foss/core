package com.otusfoss.core.designsystem.shared.filters.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.selection.FilterTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/** One group of choices in a filter panel: a small `text2` [label] above its chips, which wrap. */
@Composable
public fun FilterSection(
    label: String,
    modifier: Modifier = Modifier,
    chips: @Composable FlowRowScope.() -> Unit,
) {
    FilterGroup(label, modifier) {
        FlowRow(
            Modifier.overhang((Sizes.touchTarget - Sizes.chipHeight) / 2),
            horizontalArrangement = Arrangement.spacedBy(FilterTokens.chipGap),
            content = chips,
        )
    }
}

/** A small `text2` [label] above one control as wide as the panel, such as a toggle or a card. */
@Composable
public fun FilterGroup(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(FilterTokens.labelGap)) {
        Text(
            label,
            Modifier.semantics { heading() },
            style = panelTextStyle(),
            color = OtusColors.text2,
            fontSize = TypeScale.label,
            fontWeight = FontWeight.SemiBold,
            lineHeight = FilterTokens.labelLineHeight,
        )
        content()
    }
}

/** The [rows] of a filter page, such as [FilterValueRow]s. Their height spaces them from the groups around. */
@Composable
public fun FilterRows(rows: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().overhang(FilterTokens.rowsOverhang), content = rows)
}

/**
 * Takes [amount] less room above and below than the content is tall. The empty part of a chip's touch
 * target or a row then reaches into the gap around it instead of making the gap wider.
 */
private fun Modifier.overhang(amount: Dp): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val offset = amount.roundToPx()
        layout(placeable.width, (placeable.height - offset * 2).coerceAtLeast(0)) { placeable.place(0, -offset) }
    }
