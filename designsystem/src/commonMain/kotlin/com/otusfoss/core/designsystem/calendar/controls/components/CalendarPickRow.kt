package com.otusfoss.core.designsystem.calendar.controls.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.folders.elements.FolderColorSwatch
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickRowFrame
import com.otusfoss.core.designsystem.shared.selection.components.PickStyle
import com.otusfoss.core.designsystem.shared.selection.components.rowHeight
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.calendar.CalendarControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/**
 * A calendar to pick: its dot, its [name], and a check at the end while it is [selected]. Put the
 * rows of a choice in a `RowGroup`, such as the calendars in the "Default calendar" sheet.
 */
@Composable
public fun CalendarPickRow(
    name: String,
    color: FolderColor,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mark = PickMark(selected, style = PickStyle.Check)
    PickRowFrame(
        mark,
        onClick,
        modifier.heightIn(min = mark.style.rowHeight(hasSubtitle = false)),
        leading = {
            Box(Modifier.size(Sizes.iconSize), contentAlignment = Alignment.Center) {
                FolderColorSwatch(color, size = CalendarControlTokens.dotSize)
            }
        },
    ) {
        FadingText(name, Modifier.fillMaxWidth(), OtusColors.text1, TextUnit.Unspecified)
    }
}
