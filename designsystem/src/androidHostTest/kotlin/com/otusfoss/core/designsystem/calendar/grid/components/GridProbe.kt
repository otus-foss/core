package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens

/** Where a time stands in a grid that has not scrolled, at one pixel per dp. */
internal fun yOf(
    hour: Int,
    minute: Int = 0,
): Float = TimeGridTokens.edge.value + minutesHigh(hour * MINUTES_PER_HOUR + minute).value

/** An event on the demo week's Wednesday. */
internal fun meeting(
    title: String,
    from: String,
    until: String,
) = DemoGrid.event(title, null, FolderColor.Blue, DemoGrid.wednesday, from, until)

internal fun hasClickLabel(label: String) =
    SemanticsMatcher("click label is $label") { it.config.getOrNull(SemanticsActions.OnClick)?.label == label }
