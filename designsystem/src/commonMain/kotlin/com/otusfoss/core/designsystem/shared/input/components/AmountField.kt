package com.otusfoss.core.designsystem.shared.input.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.input.elements.FadingField
import com.otusfoss.core.designsystem.shared.input.elements.FieldLabel
import com.otusfoss.core.designsystem.shared.input.elements.InputKind
import com.otusfoss.core.designsystem.shared.input.elements.inputFrame
import com.otusfoss.core.designsystem.shared.selection.components.Dropdown
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickRow
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.overlays.MenuTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A labelled number with its unit: the [amount] on the number keyboard at the start, and the
 * [unit] at the end as a button that lists the other [units], such as KB, MB, and GB for a size
 * or minutes, hours, and days for a time. Only digits and one decimal point are taken, and digits of
 * other scripts turn into 0 to 9.
 */
@Composable
public fun <U> AmountField(
    label: String,
    amount: String,
    onAmountChange: (String) -> Unit,
    unit: U,
    units: List<U>,
    unitLabel: (U) -> String,
    onUnitChange: (U) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
) {
    val style = panelTextStyle()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.iconGap)) {
        FieldLabel(label)
        BasicTextField(
            value = amount,
            onValueChange = { typed -> if (typed.isAmount()) onAmountChange(typed.withAsciiDigits()) },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "$label in ${unitLabel(unit)}" },
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(OtusColors.accentLight),
            keyboardOptions =
                KeyboardOptions(
                    autoCorrectEnabled = false,
                    keyboardType = InputKind.Decimal.keyboardType,
                ),
            decorationBox = { field ->
                Row(Modifier.inputFrame(endsWithButton = true), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (amount.isEmpty()) FadingText(placeholder, Modifier, OtusColors.text3)
                        FadingField(field)
                    }
                    UnitButton(unit, units, unitLabel, onUnitChange)
                }
            },
        )
    }
}

/** The unit at the field's end, a touch target tall, which opens the list of units. */
@Composable
private fun <U> UnitButton(
    unit: U,
    units: List<U>,
    unitLabel: (U) -> String,
    onUnitChange: (U) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val interactions = remember { MutableInteractionSource() }
    Box {
        Row(
            Modifier
                .heightIn(min = Sizes.touchTarget)
                .clickable(interactions, indication = null, role = Role.Button) { open = true }
                .controlPressFeedback(interactions)
                .padding(horizontal = SheetTokens.gap)
                .semantics { contentDescription = "Unit, ${unitLabel(unit)}" },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap),
        ) {
            Text(unitLabel(unit), style = panelTextStyle(), color = OtusColors.text2)
            Symbol(Res.drawable.symbol_expand_more)
        }
        if (open) {
            Dropdown({ open = false }, alignEnd = true, width = MenuTokens.minWidth) {
                units.forEach { option ->
                    PickRow(unitLabel(option), null, PickMark(option == unit), {
                        open = false
                        onUnitChange(option)
                    })
                }
            }
        }
    }
}

/** Digits with at most one decimal point, in either notation, or nothing. */
private fun String.isAmount(): Boolean = all { it.isDigit() || it in DECIMALS } && count { it in DECIMALS } <= 1

/** Digits of any script as 0 to 9, and the Arabic decimal separator as a point, which number parsing reads. */
private fun String.withAsciiDigits(): String =
    map { if (it.isDigit()) it.digitToInt().digitToChar() else it }.joinToString("").replace(ARABIC_DECIMAL, '.')

private const val ARABIC_DECIMAL = '\u066B'
private const val DECIMALS = ".,$ARABIC_DECIMAL"
