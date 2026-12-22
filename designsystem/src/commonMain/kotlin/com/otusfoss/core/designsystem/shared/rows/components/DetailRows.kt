package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.DetailsTableTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * Label and value rows, such as a message's sender details: From, To, Date, and Folders. The labels
 * line up in a narrow `text3` column that grows with the font scale and wraps a long label to a
 * second line, and hairlines separate the rows. They draw no background, so they sit straight on a
 * panel. When [divided], a hairline also separates the first row from what sits above. [density]
 * is compact for details on a panel. Regular rows stand on a page: tall enough to hold a button,
 * such as a
 * [ValueButton][com.otusfoss.core.designsystem.shared.settings.elements.ValueButton] in
 * [content][DetailLine], with a form's hairlines and the text inset from their ends.
 */
@Composable
public fun DetailRows(
    rows: List<DetailLine>,
    modifier: Modifier = Modifier,
    divided: Boolean = false,
    density: RowDensity = RowDensity.Compact,
) {
    val regular = density == RowDensity.Regular
    val minHeight = if (regular) DetailsTableTokens.regularHeight else Dp.Unspecified
    val vertical = if (regular) DetailsTableTokens.regularPadding else DetailsTableTokens.padding
    val inset = if (regular) DetailsTableTokens.regularInset else 0.dp
    val line = if (regular) OtusColors.bgLight else OtusColors.strokeBgDark
    val labelWidth = DetailsTableTokens.labelWidth * LocalDensity.current.fontScale
    Column(modifier.fillMaxWidth()) {
        rows.forEachIndexed { index, row ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .topHairline(line) { divided || index > 0 }
                    .heightIn(min = minHeight)
                    .padding(horizontal = inset, vertical = vertical),
                horizontalArrangement = Arrangement.spacedBy(DetailsTableTokens.padding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    row.label,
                    Modifier.width(labelWidth),
                    style = panelTextStyle(),
                    color = OtusColors.text3,
                    fontSize = DetailsTableTokens.labelSize,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Box(Modifier.weight(1f)) { row.content() }
            }
        }
    }
}
