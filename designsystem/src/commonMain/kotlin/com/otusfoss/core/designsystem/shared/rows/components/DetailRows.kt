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
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The details of something on its page, such as an event's date, time, and place: a `text3` label
 * and its value. The rows line up with those of the form that edits them, are tall enough for a
 * button, such as a [ValueButton][com.otusfoss.core.designsystem.shared.settings.elements.ValueButton]
 * in [content][DetailLine], and their label column grows with the font scale.
 */
@Composable
public fun DetailRows(
    rows: List<DetailLine>,
    modifier: Modifier = Modifier,
) {
    val labelWidth = FormTokens.labelWidth * LocalDensity.current.fontScale
    Column(modifier.fillMaxWidth()) {
        rows.forEach { row ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = FormTokens.rowHeight)
                    .padding(horizontal = PageTokens.textInset),
                horizontalArrangement = Arrangement.spacedBy(FormTokens.labelGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    row.label,
                    Modifier.width(labelWidth),
                    style = panelTextStyle(),
                    color = OtusColors.text3,
                    fontSize = TypeScale.label,
                )
                Box(Modifier.weight(1f)) { row.content() }
            }
        }
    }
}
