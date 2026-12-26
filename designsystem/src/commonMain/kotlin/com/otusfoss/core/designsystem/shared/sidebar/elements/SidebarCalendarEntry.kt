package com.otusfoss.core.designsystem.shared.sidebar.elements

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.SymbolTone
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens

/**
 * A calendar in the sidebar, which a tap shows or hides: a filled check in its [color] while
 * [shown], else a ring and a quieter [name]. Screen readers hear a checkbox. Rows follow each
 * other without gaps, like a [SidebarEntry].
 */
@Composable
public fun SidebarCalendarEntry(
    name: String,
    color: FolderColor,
    shown: Boolean,
    onShownChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    val text by animateColorAsState(
        if (shown) OtusColors.text1 else OtusColors.text2,
        motionTween(MotionSpeed.Quick),
        label = "Calendar name",
    )
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = SidebarTokens.entryHeight)
            .toggleable(shown, interactions, indication = null, role = Role.Checkbox, onValueChange = onShownChange)
            .sidebarRow(Color.Transparent, interactions)
            .padding(horizontal = SidebarTokens.entryPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SidebarTokens.iconGap),
    ) {
        ShownMark(color, shown)
        FadingText(name, Modifier.weight(1f), text, TextUnit.Unspecified)
    }
}

/** A disc with a tick, or a ring, both in the calendar's color, so the two differ by shape too. */
@Composable
private fun ShownMark(
    color: FolderColor,
    shown: Boolean,
) {
    Crossfade(shown, animationSpec = motionTween(MotionSpeed.Quick), label = "Calendar shown") { filled ->
        val mark =
            if (filled) {
                Modifier.background(color.mark, CircleShape)
            } else {
                Modifier.border(SidebarTokens.calendarRing, color.mark, CircleShape)
            }
        Box(Modifier.size(SidebarTokens.iconSize).then(mark), contentAlignment = Alignment.Center) {
            if (filled) Tick()
        }
    }
}

/** Cut out of the disc in the sidebar's own color. */
@Composable
private fun Tick() {
    CompositionLocalProvider(LocalContentColor provides OtusColors.bgDark, LocalContentAlpha provides 1f) {
        Symbol(Res.drawable.symbol_check, size = SidebarTokens.calendarTick, tone = SymbolTone.Solid)
    }
}
