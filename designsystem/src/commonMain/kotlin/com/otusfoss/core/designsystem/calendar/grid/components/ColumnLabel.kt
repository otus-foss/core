package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** A column's name above a grid. The column of [today] takes the accent color and says so. */
@Composable
internal fun ColumnLabel(
    name: String,
    modifier: Modifier,
    today: Boolean = false,
) {
    FadingText(
        name,
        modifier.padding(start = TimeGridTokens.columnLabelStart).semantics {
            heading()
            if (today) contentDescription = "$name, today"
        },
        if (today) OtusColors.accentLight else OtusColors.text1,
        TypeScale.label,
        FontWeight.SemiBold,
        TimeGridTokens.columnLabelLine,
    )
}
