package com.otusfoss.core.designsystem.calendar.controls.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.ChipFrame
import com.otusfoss.core.designsystem.shared.controls.elements.ChipFrameStyle
import com.otusfoss.core.designsystem.shared.controls.elements.ChipLayout
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.arrangement
import com.otusfoss.core.designsystem.shared.controls.elements.contentModifier
import com.otusfoss.core.designsystem.shared.controls.elements.reportControlVisualBounds
import com.otusfoss.core.designsystem.shared.controls.elements.spokenAsButton
import com.otusfoss.core.designsystem.shared.folders.elements.FolderColorSwatch
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.calendar.CalendarControlTokens
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/**
 * A calendar's dot and [name] in a pill that sits across the panel's edge. With [onClick] it is a
 * button with a chevron that picks another calendar; without, it only says which calendar.
 */
@Composable
public fun CalendarChip(
    name: String,
    color: FolderColor,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val spoken = "Calendar: $name"
    if (onClick == null) {
        CalendarPill(modifier.clearAndSetSemantics { contentDescription = spoken }) { CalendarLabel(name, color) }
    } else {
        ChipFrame(
            onClick,
            modifier.spokenAsButton(spoken, onClick),
            selected = null,
            enabled = true,
            style = ChipFrameStyle(OtusColors.bgDark),
        ) {
            CalendarLabel(name, color)
            Symbol(Res.drawable.symbol_expand_more)
        }
    }
}

/** The look of a chip without the action, on the same footprint, so both sit at the same height. */
@Composable
private fun CalendarPill(
    modifier: Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val layout = ChipLayout()
    Box(modifier.sizeIn(minHeight = Sizes.touchTarget), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.reportControlVisualBounds(),
            shape = CircleShape,
            color = OtusColors.bgDark,
            contentColor = OtusColors.text1,
            border = BorderStroke(Sizes.borderWidth, OtusColors.strokeBgDark),
        ) {
            Row(
                layout.contentModifier(),
                horizontalArrangement = layout.arrangement(),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

@Composable
private fun CalendarLabel(
    name: String,
    color: FolderColor,
) {
    FolderColorSwatch(
        color,
        Modifier.padding(end = CalendarControlTokens.dotGap),
        size = CalendarControlTokens.dotSize,
    )
    FadingText(name, Modifier.widthIn(max = ControlTokens.chipNameMaxWidth), Color.Unspecified, TextUnit.Unspecified)
}
