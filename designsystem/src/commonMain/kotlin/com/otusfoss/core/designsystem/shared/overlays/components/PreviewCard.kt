package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.LocalContentColor
import androidx.compose.material.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.offset
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.PreviewTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * What a [PreviewOverlay] shows of its item. Screen readers hear [title] as the preview opens. The
 * [header] stays at the card's top while the [body] under it scrolls. The body's own links and
 * buttons take no taps, since a tap on the card opens the item. A card that [lifts] is the row
 * itself, raised off its page: it takes the raised color, and its header already opens the item.
 */
public class PreviewCard<T>(
    public val title: String,
    public val header: @Composable (T) -> Unit,
    public val lifts: Boolean = false,
    public val body: @Composable (T) -> Unit = {},
)

/** The card, whose height follows its content as that loads. */
@Composable
internal fun <T> PreviewCardSurface(
    item: T,
    card: PreviewCard<T>,
    onOpen: () -> Unit,
    modifier: Modifier,
) {
    val shape = SmoothCornerShape(PreviewTokens.radius)
    CompositionLocalProvider(LocalContentColor provides OtusColors.text1) {
        ProvideTextStyle(panelTextStyle()) {
            Column(
                modifier
                    .clip(shape)
                    .background(if (card.lifts) OtusColors.bgDark else OtusColors.bgRegular)
                    .strokeBorder(
                        Sizes.borderWidth,
                        if (card.lifts) OtusColors.surfaceEdge else OtusColors.bgLight,
                        shape,
                    ).opensOnTap(onOpen)
                    .animateContentSize(motionTween()),
            ) {
                if (card.lifts) return@Column Box(Modifier.cutToCard()) { card.header(item) }
                // Keyboards and screen readers open the item from its header; touches reach the whole card.
                Box(
                    Modifier.fillMaxWidth().clickable(
                        remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = "Open",
                        role = Role.Button,
                        onClick = onOpen,
                    ),
                ) { card.header(item) }
                Box(Modifier.weight(1f, fill = false).fillMaxWidth().fadeCutEdges()) { card.body(item) }
            }
        }
    }
}

/**
 * Keeps a lifted row as wide as it is on its page, so its text stays where it is, and centers it in the
 * narrower card.
 */
private fun Modifier.cutToCard(): Modifier =
    layout { measurable, constraints ->
        val overhang = PreviewTokens.rowOverhang.roundToPx()
        val row = measurable.measure(constraints.offset(horizontal = overhang * 2))
        layout(row.width - overhang * 2, row.height) { row.place(-overhang, 0) }
    }

/** Fades both edges into the card's color, by color since a web view cannot fade by its own opacity. */
private fun Modifier.fadeCutEdges(): Modifier =
    drawWithContent {
        drawContent()
        val solid = OtusColors.bgRegular
        val clear = solid.copy(alpha = 0f)
        val top = PreviewTokens.topFade.toPx().coerceAtMost(size.height)
        drawRect(Brush.verticalGradient(listOf(solid, clear), startY = 0f, endY = top), size = size.copy(height = top))
        val bottom = PreviewTokens.fade.toPx().coerceAtMost(size.height)
        val start = size.height - bottom
        drawRect(
            Brush.verticalGradient(listOf(clear, solid), startY = start, endY = size.height),
            topLeft = Offset(0f, start),
        )
    }

/**
 * Runs [onOpen] for a tap anywhere inside, before a link or button there gets it. A drag stays with
 * what it started on, and a hold does nothing, nor does a tap the closing preview already took.
 */
@Composable
private fun Modifier.opensOnTap(onOpen: () -> Unit): Modifier {
    val currentOnOpen by rememberUpdatedState(onOpen)
    return pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(pass = PointerEventPass.Initial)
            val up = awaitLift(down) ?: return@awaitEachGesture
            up.consume()
            if (up.uptimeMillis - down.uptimeMillis < viewConfiguration.longPressTimeoutMillis) currentOnOpen()
        }
    }
}

/** The finger of [down] lifting where it went down; null once it drags or something else takes it. */
private suspend fun AwaitPointerEventScope.awaitLift(down: PointerInputChange): PointerInputChange? {
    while (true) {
        val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
        val taken = change == null || change.isConsumed
        if (taken || (change.position - down.position).getDistance() > viewConfiguration.touchSlop) return null
        if (!change.pressed) return change
    }
}
