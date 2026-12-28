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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.designsystem.shared.selection.elements.LocalWheelHold
import com.otusfoss.core.designsystem.shared.selection.elements.WheelHold
import com.otusfoss.core.designsystem.shared.selection.elements.WheelPicker
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.selection.WheelTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle
import kotlinx.datetime.Month

/**
 * The wheels of a date or time side by side across a sheet, which shows fewer rows where it is short.
 * [hold] stops them when the sheet is done.
 */
@Composable
internal fun ColumnScope.DateWheels(
    hold: WheelHold,
    wheels: @Composable RowScope.() -> Unit,
) {
    CompositionLocalProvider(LocalWheelHold provides hold) {
        Row(
            Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .padding(horizontal = WheelTokens.side)
                .padding(top = WheelTokens.top, bottom = WheelTokens.bottom),
            content = wheels,
        )
    }
}

/** One wheel under its [title]; see [WheelPicker] for [loops]. */
@Composable
internal fun DatePickerColumn(
    title: String,
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    loops: Boolean = false,
) {
    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(WheelTokens.captionGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            title,
            color = OtusColors.text2,
            style = wholeLineStyle(SettingTokens.descriptionSize, SettingTokens.descriptionLineHeight),
        )
        WheelPicker(
            title,
            options,
            selected,
            onSelect,
            Modifier.weight(1f, fill = false).height(WheelTokens.height),
            loops,
        )
    }
}

internal val MONTH_NAMES: List<String> = Month.entries.map { it.fullName }
