package com.otusfoss.core.designsystem.theme.tokens.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** Theme cards, accent swatches, and color sliders on the theme settings page, and folder color swatches. */
public object ThemeTokens {
    public val cardRadius: Dp = CornerTokens.surface
    public val cardPadding: Dp = 14.dp
    public val cardGap: Dp = 8.dp
    public val cardTitleSize: TextUnit = TypeScale.label
    public val cardTitleLineHeight: TextUnit = 20.sp

    /** The title's row, as tall as the more button beside it on the selected card. */
    public val cardTitleHeight: Dp = 24.dp

    /** A card's colors as discs in two rows, each [ringStep] from the next and the lower row [ringDrop] down. */
    public val ringSize: Dp = 36.dp
    public val ringStep: Dp = 30.dp
    public val ringDrop: Dp = 26.dp

    /** The dot of a color on the row that changes it. */
    public val colorDot: Dp = 28.dp

    public val swatchSize: Dp = 30.dp
    public val swatchTargetWidth: Dp = 40.dp
    public val swatchRing: Dp = 2.dp

    /** The ring and the gap between it and the swatch. */
    public val swatchRingSpace: Dp = 4.dp
    public val swatchCheck: Dp = 16.dp
    public val swatchAddIcon: Dp = 18.dp
    public val swatchGap: Dp = 2.dp

    /** The phone preview above the theme cards: its card, pills, message rows, and action bar. */
    public val phoneWidth: Dp = 313.dp
    public val phoneRadius: Dp = 30.dp
    public val previewPadding: Dp = 10.dp
    public val previewGap: Dp = 8.dp
    public val previewRowPadding: Dp = 11.dp
    public val previewRowGap: Dp = 10.dp
    public val previewRowInset: Dp = 5.dp
    public val previewAvatar: Dp = 34.dp
    public val previewDetailSize: TextUnit = 11.sp
    public val previewDetailLineHeight: TextUnit = 15.sp
    public val previewSubjectSize: TextUnit = 12.sp
    public val previewSubjectLineHeight: TextUnit = 17.sp
    public val previewIcon: Dp = 14.dp
    public val previewIconGap: Dp = 6.dp
    public val previewBarHeight: Dp = 47.dp
    public val previewBarPadding: Dp = 7.dp
    public val previewBarAction: Dp = 41.dp

    /** How small full-size parts are drawn on the phone, so an action bar comes out [previewBarHeight] tall. */
    public val previewScale: Float = previewBarHeight / ActionBarTokens.height

    /** The color sheet's picked color above its hex code, and the pill in the phone preview. */
    public val customColorSize: Dp = 64.dp
    public val colorGap: Dp = 6.dp
    public val customPillHeight: Dp = 28.dp
    public val customPillPadding: Dp = 10.dp

    /** The check on a selected swatch; it sits on the accent itself, never on the page. */
    public val onSwatch: Color = Color(0xFFFFFFFF)

    /** The colored dot inside a value button, such as the current accent. */
    public val valueDot: Dp = 18.dp

    /** The folder color circle beside each option in the folder color sheet. */
    public val folderSwatch: Dp = 20.dp

    public val sliderHeight: Dp = 32.dp
    public val sliderThumb: Dp = 28.dp
    public val sliderThumbBorder: Dp = 3.dp

    /** Between a slider's label and its track. */
    public val sliderLabelGap: Dp = 12.dp

    /** Above and below a slider, so it takes a full touch target. */
    public val sliderGap: Dp = (Sizes.touchTarget - sliderHeight) / 2
}
