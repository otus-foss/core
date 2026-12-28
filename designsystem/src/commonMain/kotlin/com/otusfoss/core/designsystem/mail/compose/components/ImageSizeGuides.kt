package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.actionbar.components.FadeRoom
import com.otusfoss.core.designsystem.shared.pages.components.LocalBottomClearance
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.editing.ComposeTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlin.math.roundToInt

/**
 * The pill under the guides while dragging: the preset's name, or the size in pixels. It stays above
 * the bar and the page's fade where the image reaches down to them or below them.
 */
@Composable
internal fun SizeLabel(
    sizing: ImageSizing,
    height: Dp,
    modifier: Modifier,
) {
    val label =
        sizing.presets.firstOrNull { it.width == sizing.width }?.name
            ?: "${sizing.width.value.roundToInt()} × ${height.value.roundToInt()} px"
    val bars = LocalBottomClearance.current
    Text(
        label,
        modifier
            // From the image's bottom end: past the guides and their labels, centered on the handle.
            .layout { measurable, constraints ->
                val pill = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                val drop = (ComposeTokens.chosenGuideReach + ComposeTokens.guideLabelHeight).roundToPx()
                layout(0, 0) {
                    val room =
                        coordinates?.let { image ->
                            val bottom = image.findRootCoordinates().size.height - image.positionInRoot().y
                            (bottom - (bars?.let { it.height + FadeRoom } ?: 0.dp).toPx()).roundToInt() - pill.height
                        }
                    pill.place(-pill.width / 2, minOf(drop, room ?: drop))
                }
            }.background(OtusColors.text1, CircleShape)
            .padding(horizontal = Spacing.l, vertical = Spacing.s),
        style = panelTextStyle(),
        color = OtusColors.bgDark,
        fontSize = TypeScale.label,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        softWrap = false,
    )
}

/**
 * A line at each preset's width, reaching below the image, with its short label centered under it.
 * The line of the preset the width matches is in the accent and longer.
 */
@Composable
internal fun SizeGuides(
    sizing: ImageSizing,
    modifier: Modifier,
) {
    val measurer = rememberTextMeasurer()
    val style = panelTextStyle().merge(TextStyle(fontSize = TypeScale.label))
    Canvas(modifier) {
        // Widths count from the image's start edge, which stays put while it is resized.
        val mirrored = layoutDirection == LayoutDirection.Rtl
        sizing.presets.forEach { preset ->
            val chosen = preset.width == sizing.width
            val reach = if (chosen) ComposeTokens.chosenGuideReach else ComposeTokens.guideReach
            val along = preset.width.toPx()
            val x = if (mirrored) size.width - along else along
            drawLine(
                if (chosen) OtusColors.accentLight else OtusColors.text3,
                Offset(x, 0f),
                Offset(x, size.height + reach.toPx()),
                ComposeTokens.guideWidth.toPx(),
            )
            val color = if (chosen) OtusColors.text1 else OtusColors.text2
            val weight = if (chosen) FontWeight.SemiBold else null
            val text = measurer.measure(preset.short, style.copy(color = color, fontWeight = weight))
            // Centered on its line, but kept between the image's start and the widest size.
            val widest = sizing.range.endInclusive.toPx()
            val start = (along - text.size.width / 2f).coerceIn(0f, (widest - text.size.width).coerceAtLeast(0f))
            val left = if (mirrored) size.width - start - text.size.width else start
            drawText(text, topLeft = Offset(left, size.height + ComposeTokens.chosenGuideReach.toPx()))
        }
    }
}
