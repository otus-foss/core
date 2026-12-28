package com.otusfoss.core.designsystem.shared.folders.elements

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A folder's place in the tree on one line, such as "Finance / Invoices": the parents in `text3`
 * and the leaf, the folder itself, in `text1`. It never cuts a parent's name. When the whole path
 * does not fit, the parents nearest the root give way first, so the closest ones still tell same
 * named folders apart; the leaf fades out at its end only when even it does not fit.
 */
@Composable
public fun FolderPath(
    path: List<String>,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = TextUnit.Unspecified,
) {
    Layout(
        content = {
            // The slash follows the layout's direction, so it stays between the two names, and each name
            // keeps its own.
            val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val direction = if (rtl) TextDirection.Rtl else TextDirection.Ltr
            path.dropLast(1).forEach { parent ->
                Text(
                    (if (rtl) "$ISOLATE$parent$END_ISOLATE" else parent) + SEPARATOR,
                    style = panelTextStyle().copy(textDirection = direction),
                    color = OtusColors.text3,
                    fontSize = fontSize,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            FadingText(path.lastOrNull().orEmpty(), Modifier, fontSize = fontSize)
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val leaf = measurables.last()
        val leafWidth = leaf.maxIntrinsicWidth(constraints.maxHeight)
        val parents = measurables.dropLast(1)
        val widths = parents.map { it.maxIntrinsicWidth(constraints.maxHeight) }
        val dropped =
            parents.indices.firstOrNull { first -> widths.drop(first).sum() + leafWidth <= constraints.maxWidth }
                ?: parents.size
        val loose = Constraints(maxWidth = constraints.maxWidth, maxHeight = constraints.maxHeight)
        val shown = parents.drop(dropped).map { it.measure(loose) }
        val start = shown.sumOf { it.width }
        val leafRoom = if (constraints.hasBoundedWidth) constraints.maxWidth - start else Constraints.Infinity
        val leafPlaceable = leaf.measure(loose.copy(maxWidth = leafRoom))
        val height = (shown + leafPlaceable).maxOf { it.height }
        layout((start + leafPlaceable.width).coerceAtLeast(constraints.minWidth), height) {
            (shown + leafPlaceable).fold(0) { x, piece ->
                piece.placeRelative(x, 0)
                x + piece.width
            }
        }
    }
}

internal const val SEPARATOR = " / "

/** Unicode's "first strong isolate" and its end, around a name whose direction may differ. */
private const val ISOLATE = '\u2068'
private const val END_ISOLATE = '\u2069'
