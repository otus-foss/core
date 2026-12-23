package com.otusfoss.core.designsystem.shared.controls.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A way out and a way forward side by side, such as Cancel and Delete: [secondary] in a control's
 * grey and [primary] in the accent. Both are equally wide until a label needs more, which it takes
 * from the other. Each greys out while it is not enabled. Screen readers announce a changed
 * primary label politely.
 */
@Composable
public fun ButtonPair(
    secondary: UiAction,
    primary: UiAction,
    modifier: Modifier = Modifier,
) {
    Layout(
        {
            PairButton(secondary) { ButtonLabel(secondary.label) }
            PairButton(primary, accented = true) { PrimaryLabel(primary.label) }
        },
        modifier.fillMaxWidth(),
    ) { (start, end), constraints ->
        val gap = ControlTokens.pairGap.roundToPx()
        val width = constraints.maxWidth - gap
        val primaryWidth = pairPrimaryWidth(width, start.maxIntrinsicWidth(0), end.maxIntrinsicWidth(0))
        val secondaryWidth = width - primaryWidth
        val height =
            maxOf(
                start.minIntrinsicHeight(secondaryWidth),
                end.minIntrinsicHeight(primaryWidth),
                ControlTokens.pairHeight.roundToPx(),
                constraints.minHeight,
            )
        val placedSecondary = start.measure(Constraints.fixed(secondaryWidth, height))
        val placedPrimary = end.measure(Constraints.fixed(primaryWidth, height))
        layout(constraints.maxWidth, height) {
            placedSecondary.placeRelative(0, 0)
            placedPrimary.placeRelative(secondaryWidth + gap, 0)
        }
    }
}

/**
 * Half of [width], or what keeps both labels on one line. When both cannot, a label that fits into
 * its half keeps one line and the other wraps; two long labels wrap in equal halves.
 */
internal fun pairPrimaryWidth(
    width: Int,
    secondaryNeeds: Int,
    primaryNeeds: Int,
): Int {
    val half = width / 2
    val spare = width - secondaryNeeds
    return if (primaryNeeds > half) {
        primaryNeeds.coerceAtMost(maxOf(spare, half))
    } else {
        half.coerceAtMost(spare).coerceAtLeast(primaryNeeds)
    }
}

/** A primary button's label, in the color its button gives its content. */
@Composable
internal fun PrimaryLabel(label: String) {
    ButtonLabel(label, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}

@Composable
private fun ButtonLabel(
    label: String,
    modifier: Modifier = Modifier,
) {
    Text(
        label,
        modifier,
        style = panelTextStyle(),
        color = LocalContentColor.current,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
    )
}

/** One of the two, [accented] when it is the way forward. */
@Composable
private fun PairButton(
    button: UiAction,
    accented: Boolean = false,
    label: @Composable () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val filled = accented && button.enabled
    val content =
        when {
            !button.enabled -> OtusColors.text3
            accented -> OtusColors.onAccent
            else -> OtusColors.text1
        }
    Box(
        Modifier
            .clickable(
                interactions,
                indication = null,
                enabled = button.enabled,
                role = Role.Button,
                onClick = button.onClick,
            ).controlPressFeedback(interactions)
            .then(
                if (filled) {
                    Modifier.background(OtusColors.accentDark, CircleShape)
                } else {
                    Modifier.controlSurface(CircleShape)
                },
            ).padding(horizontal = ControlTokens.pairInset, vertical = Spacing.iconGap),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides content, content = label)
    }
}
