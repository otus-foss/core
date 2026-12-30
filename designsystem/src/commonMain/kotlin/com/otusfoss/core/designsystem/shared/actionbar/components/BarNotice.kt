package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.TextAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * A strip just above a page's action bar for what keeps its main action from running, such as
 * "Budget.xlsx couldn't upload": an [icon], the [text], and an [actionLabel] button in the accent that
 * runs [onAction], such as Retry. Text that does not fit fades out before the button.
 */
@Composable
public fun BarNotice(
    icon: DrawableResource,
    text: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BarStrip(
        icon,
        text,
        modifier
            .raisedSurface(SmoothCornerShape(ActionBarTokens.noticeRadius))
            .padding(start = ActionBarTokens.noticeStart, end = ActionBarTokens.noticeActionInset),
    ) {
        ProvideTextStyle(panelTextStyle().copy(fontSize = ActionBarTokens.subtitleSize)) {
            TextAction(actionLabel, onAction, ActionBarTokens.noticeActionInset, color = OtusColors.accentLight)
        }
    }
}

/**
 * A strip just above a page's action bar that sums up in [text] what its main action takes along,
 * such as "3 files, reminds Mon Nov 9", after an [icon]. The whole strip is a button that shows all of
 * it through [onOpen].
 */
@Composable
public fun BarSummary(
    icon: DrawableResource,
    text: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = SmoothCornerShape(ActionBarTokens.summaryRadius)
    BarStrip(
        icon,
        text,
        modifier
            .raisedSurface(shape)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(start = ActionBarTokens.summaryStart, end = ActionBarTokens.noticeStart),
    ) { MutedSymbol(Res.drawable.symbol_expand_more, ActionBarTokens.summaryChevronSize) }
}

/** One line of [text] after its [icon], with [end] at its end. */
@Composable
private fun BarStrip(
    icon: DrawableResource,
    text: String,
    modifier: Modifier,
    end: @Composable () -> Unit,
) {
    Row(
        // The surface comes first, so the strip is as wide and as tall as what it draws.
        Modifier.fillMaxWidth().then(modifier).heightIn(min = ActionBarTokens.noticeHeight),
        horizontalArrangement = Arrangement.spacedBy(ActionBarTokens.noticeGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MutedSymbol(icon, Sizes.iconSize)
        FadingText(text, Modifier.weight(1f), OtusColors.text1, ActionBarTokens.subtitleSize)
        end()
    }
}

@Composable
private fun MutedSymbol(
    icon: DrawableResource,
    size: Dp,
) {
    CompositionLocalProvider(LocalContentColor provides OtusColors.text2) { Symbol(icon, size = size) }
}
