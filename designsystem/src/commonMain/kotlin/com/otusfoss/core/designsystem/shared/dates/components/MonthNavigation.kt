package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_left
import com.otusfoss.core.designsystem.shared.controls.elements.AnimatedText
import com.otusfoss.core.designsystem.shared.controls.elements.ChipFrame
import com.otusfoss.core.designsystem.shared.controls.elements.ChipLayout
import com.otusfoss.core.designsystem.shared.controls.elements.ChipWidth
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/** The month and year on a pill between two arrows. The caller owns the displayed month and allowed range. */
@Composable
public fun MonthNavigation(
    label: MonthNavigationLabel,
    onPrevious: () -> Unit,
    onChooseMonth: () -> Unit,
    onNext: () -> Unit,
    previousEnabled: Boolean = true,
    nextEnabled: Boolean = true,
) {
    val spoken = "${label.month} ${label.year}"
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton("Previous month", onPrevious, enabled = previousEnabled, look = IconButtonLook.Plain) {
            Symbol(Res.drawable.symbol_chevron_left, mirrorInRtl = true)
        }
        ChipFrame(
            onChooseMonth,
            Modifier.weight(1f).semantics { text = AnnotatedString(spoken) },
            selected = null,
            enabled = true,
            layout = monthLayout,
        ) { MonthLabel(label) }
        IconButton("Next month", onNext, enabled = nextEnabled, look = IconButtonLook.Plain) {
            Box(Modifier.rotate(CalendarTokens.HALF_TURN)) {
                Symbol(Res.drawable.symbol_chevron_left, mirrorInRtl = true)
            }
        }
    }
}

private val monthLayout =
    ChipLayout(
        ChipWidth.Fill,
        height = CalendarTokens.monthHeight,
        start = CalendarTokens.pillInset,
        end = CalendarTokens.pillInset,
    )

@Composable
private fun MonthLabel(label: MonthNavigationLabel) {
    val style = panelTextStyle().copy(fontWeight = FontWeight.SemiBold)
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SheetTokens.gap),
    ) {
        AnimatedText(
            label.month,
            label.chronologicalOrder,
            Modifier.weight(CalendarTokens.MONTH_COLUMN_WEIGHT),
            style = style,
            textAlign = TextAlign.Center,
        )
        AnimatedText(
            label.year,
            label.chronologicalOrder,
            Modifier.weight(1f),
            style = style,
            textAlign = TextAlign.Center,
        )
    }
}
