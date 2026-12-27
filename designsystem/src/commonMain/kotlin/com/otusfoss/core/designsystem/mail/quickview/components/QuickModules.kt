package com.otusfoss.core.designsystem.mail.quickview.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.FittingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.QuickViewTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A quick view module of up to four [counts] in equal columns: the icon beside the number, over the
 * label. A count of nothing dims.
 */
@Composable
public fun QuickCounts(
    counts: List<QuickCount>,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth().height(quickCountsHeight())) {
        counts.forEach { count -> CountColumn(count, Modifier.weight(1f)) }
    }
}

/** The height of [QuickCounts], which follows the text size. */
@Composable
public fun quickCountsHeight(): Dp =
    QuickViewTokens.countPadding * 2 +
        QuickViewTokens.countLineHeight.toDp() +
        QuickViewTokens.labelGap +
        QuickViewTokens.labelLineHeight.toDp()

@Composable
private fun CountColumn(
    count: QuickCount,
    modifier: Modifier,
) {
    Column(
        modifier
            .quickClick("${count.label}, ${count.count}", ModuleShape, count.onClick)
            .padding(vertical = QuickViewTokens.countPadding)
            .alpha(if (count.count == 0) QuickViewTokens.EMPTY_ALPHA else 1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(QuickViewTokens.labelGap),
    ) {
        Row(
            Modifier.height(QuickViewTokens.countLineHeight.toDp()).padding(horizontal = QuickViewTokens.labelInset),
            horizontalArrangement = Arrangement.spacedBy(QuickViewTokens.countGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Symbol(count.icon, size = Sizes.iconSize)
            val number =
                TextStyle(
                    color = OtusColors.text1,
                    fontSize = QuickViewTokens.countSize,
                    fontWeight = FontWeight.SemiBold,
                )
            // The column can't grow with the text size, so a long count shrinks to keep every digit. The row does grow,
            // and a line taller than it must not shrink a count that has the width.
            FittingText(
                count.count.toString(),
                panelTextStyle().merge(number),
                Modifier.weight(1f, fill = false).wrapContentHeight(unbounded = true),
            )
        }
        QuickLabel(count.label)
    }
}

/** A module's [text] under an icon or a face, as high as its line, which fades where it does not fit. */
@Composable
internal fun QuickLabel(text: String) {
    FadingText(
        text,
        Modifier
            .height(QuickViewTokens.labelLineHeight.toDp())
            .wrapContentHeight()
            .padding(horizontal = QuickViewTokens.labelInset),
        color = OtusColors.text2,
        fontSize = QuickViewTokens.labelSize,
    )
}

/** A tap target read out as one [description], with the controls' press feedback in [shape]. */
@Composable
internal fun Modifier.quickClick(
    description: String,
    shape: Shape,
    onClick: () -> Unit,
): Modifier {
    val interactions = remember { MutableInteractionSource() }
    return controlPressFeedback(interactions, shape)
        .clickable(interactions, indication = null, onClick = onClick)
        .clearAndSetSemantics {
            contentDescription = description
            role = Role.Button
            onClick {
                onClick()
                true
            }
        }
}

/** A line's height at the user's text size. */
@Composable
internal fun TextUnit.toDp(): Dp = with(LocalDensity.current) { toDp() }

internal val ModuleShape = RoundedCornerShape(CornerTokens.row)
