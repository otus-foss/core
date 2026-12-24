package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.designsystem.shared.selection.elements.WheelPicker
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.WheelTokens
import kotlinx.datetime.Month

/** The wheels of a date or time side by side across a sheet, which shows fewer rows where it is short. */
@Composable
internal fun ColumnScope.DateWheels(wheels: @Composable RowScope.() -> Unit) {
    Row(
        Modifier
            .weight(1f, fill = false)
            .fillMaxWidth()
            .padding(start = SheetTokens.inset, end = SheetTokens.inset, bottom = Spacing.xl),
        horizontalArrangement = Arrangement.spacedBy(SheetTokens.gap),
        content = wheels,
    )
}

@Composable
internal fun DatePickerColumn(
    title: String,
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, color = OtusColors.text2, fontSize = SheetTokens.detailSize)
        WheelPicker(
            title,
            options,
            selected,
            onSelect,
            Modifier.weight(1f, fill = false).height(WheelTokens.height),
        )
    }
}

internal val MONTH_NAMES: List<String> = Month.entries.map { it.fullName }
