package com.otusfoss.core.designsystem.mail.compose.elements

import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_expand_less
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.ChipFrame
import com.otusfoss.core.designsystem.shared.controls.elements.ChipFrameStyle
import com.otusfoss.core.designsystem.shared.controls.elements.ChipLayout
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.people.SenderTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The address a message is sent from as a pill: its [avatar], the [address], which ends with an
 * ellipsis past [labelMaxWidth], and a down chevron, since tapping it opens the choice. The
 * chevron points up while what it opens is [expanded]. Screen readers read [description].
 */
@Composable
public fun AddressPill(
    address: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelMaxWidth: Dp = SenderTokens.labelMaxWidth,
    expanded: Boolean = false,
    avatar: @Composable () -> Unit,
) {
    ChipFrame(
        onClick,
        modifier.semantics { contentDescription = description },
        selected = null,
        enabled = true,
        style = ChipFrameStyle(OtusColors.bgDark),
        layout = ChipLayout(avatarFirst = true),
    ) {
        avatar()
        var clipped by remember(address) { mutableStateOf(false) }
        Text(
            address,
            Modifier
                .weight(1f, fill = false)
                .widthIn(max = labelMaxWidth)
                .fadeEnd(clipped),
            style = panelTextStyle().copy(color = Color.Unspecified),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { clipped = it.hasVisualOverflow },
        )
        Symbol(if (expanded) Res.drawable.symbol_expand_less else Res.drawable.symbol_expand_more)
    }
}

/** Fades the end of a label that does not fit, in place of an ellipsis, when [clipped]. */
@Composable
private fun Modifier.fadeEnd(clipped: Boolean): Modifier {
    if (!clipped) return this
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        val fade = ControlTokens.labelFade.toPx().coerceAtMost(size.width)
        val start = if (rtl) fade else size.width - fade
        val end = if (rtl) 0f else size.width
        drawRect(
            Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = start, endX = end),
            blendMode = BlendMode.DstIn,
        )
    }
}
