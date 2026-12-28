package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.components.SheetHeaderAction
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetFieldInset
import com.otusfoss.core.designsystem.shared.reorder.components.HALF
import com.otusfoss.core.designsystem.shared.settings.elements.ColorSlider
import com.otusfoss.core.designsystem.shared.settings.elements.HueSlider
import com.otusfoss.core.designsystem.theme.colors.Hsl
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.hslColor
import com.otusfoss.core.designsystem.theme.colors.parseHexColor
import com.otusfoss.core.designsystem.theme.colors.toHex
import com.otusfoss.core.designsystem.theme.colors.toHsl
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * Picks any color by hue, intensity and lightness, or by hex code, starting from [initial]. Done
 * runs [onPick] with the color. With [onReset], a Reset button runs it instead, such as to put back
 * the color Otus gives a theme. However the sheet closes, it then runs [onDismiss], so the caller
 * can remove it.
 */
@Composable
public fun ColorSheet(
    title: String,
    initial: Color,
    onPick: (Color) -> Unit,
    onDismiss: () -> Unit,
    onReset: (() -> Unit)? = null,
) {
    // Saved, so a rotation keeps what was typed or slid.
    var argb by rememberSaveable { mutableIntStateOf(initial.toArgb()) }
    var hex by rememberSaveable { mutableStateOf(initial.toHex()) }
    var hsl by rememberSaveable(stateSaver = HslSaver) { mutableStateOf(initial.toHsl()) }
    val color = Color(argb)
    var resetting by remember { mutableStateOf(false) }
    val slide = { changed: Hsl ->
        val slid = hslColor(changed.hue, changed.saturation, changed.lightness)
        hsl = changed
        argb = slid.toArgb()
        hex = slid.toHex()
    }
    SheetFrame(
        title,
        onDismiss = onDismiss,
        // Off while the field holds half a code, which is not the color Done would save.
        done =
            UiAction("Done", enabled = parseHexColor(hex) != null) {
                if (resetting) onReset?.invoke() else onPick(Color(argb))
                onDismiss()
            },
        leadingAction =
            onReset?.let {
                { done ->
                    SheetHeaderAction("Reset", {
                        resetting = true
                        done()
                    })
                }
            },
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .sheetFieldInset()
                .padding(top = ThemeTokens.colorGap, bottom = SheetTokens.inset),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PickedColor(color)
            InputField(
                "Hex code",
                hex,
                { text ->
                    hex = text
                    val parsed = parseHexColor(text)
                    if (parsed != null) {
                        argb = parsed.toArgb()
                        hsl = parsed.toHsl()
                    }
                },
                Modifier.padding(top = ThemeTokens.colorGap * 2, bottom = Spacing.inlineGap),
                placeholder = "#5A7EA4",
            )
            HslSliders(hsl, slide)
        }
    }
}

private val HslSaver =
    listSaver<Hsl, Float>(
        save = { listOf(it.hue, it.saturation, it.lightness) },
        restore = { (hue, saturation, lightness) -> Hsl(hue, saturation, lightness) },
    )

@Composable
private fun PickedColor(color: Color) {
    Box(
        Modifier
            .size(ThemeTokens.customColorSize)
            .background(color, CircleShape)
            .border(Sizes.borderWidth, OtusColors.bgLight, CircleShape),
    )
}

/** A slider for each part of [hsl], each over the colors it can turn the picked one into. */
@Composable
private fun HslSliders(
    hsl: Hsl,
    onSlide: (Hsl) -> Unit,
) {
    LabelledSlider("Hue") { HueSlider(hsl.hue, { onSlide(hsl.copy(hue = it)) }, it) }
    LabelledSlider("Intensity") {
        ColorSlider(
            hsl.saturation,
            { onSlide(hsl.copy(saturation = it)) },
            Brush.horizontalGradient(listOf(0f, 1f).map { hslColor(hsl.hue, it, hsl.lightness) }),
            it,
        )
    }
    LabelledSlider("Lightness") {
        ColorSlider(
            hsl.lightness,
            { onSlide(hsl.copy(lightness = it)) },
            Brush.horizontalGradient(listOf(0f, HALF, 1f).map { hslColor(hsl.hue, hsl.saturation, it) }),
            it,
        )
    }
}

/** [label] over a [slider], which takes it as its name, so a screen reader hears it once. */
@Composable
private fun LabelledSlider(
    label: String,
    slider: @Composable (label: String) -> Unit,
) {
    Column(Modifier.padding(bottom = ThemeTokens.sliderGap)) {
        Text(
            label,
            Modifier.padding(horizontal = PageTokens.rowGap).clearAndSetSemantics {},
            style = panelTextStyle(),
            color = OtusColors.text2,
            fontSize = PageTokens.captionSize,
        )
        Box(Modifier.padding(top = ThemeTokens.sliderLabelGap)) { slider(label) }
    }
}
