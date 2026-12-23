package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_close
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.TextAction
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.overlays.ChoiceSheetTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * A modal sheet that slides up from the bottom edge, titled [title]. Its [done] action, the scrim,
 * Back, and swiping down anywhere on it all slide it away; then [done] runs its action and the
 * others run [onDismiss]. Without a [closeButton], the title is centered and [done] is [doneIcon]
 * at the header's end, or its label without an icon, as for an Undo that a check would misname,
 * with [leadingAction] opposite it on the same slide-away-then-done path. A tap on [done] first asks
 * [beforeDone], and the sheet stays while that is false, such as when what it saves could not be
 * saved. With a [closeButton], the
 * title starts the header and a ✕ ends it, for choices that act at once, and [done] becomes a full-
 * width primary button under [content]. The sheet is as tall as its content, up to most of the
 * screen; content with a weighted child fills that height. The keyboard lifts the content, and the
 * sheet never gets shorter than it has been, so its top stays put when the keyboard closes. A sheet
 * opened from this one's content becomes a page of it: the content cross-fades with a blur and the
 * height moves to fit, and Back or its own close returns to this content.
 */
@Composable
public fun SheetFrame(
    title: String,
    onDismiss: () -> Unit,
    done: UiAction? = UiAction("Done", onClick = onDismiss),
    closeButton: Boolean = false,
    leadingAction: (@Composable (done: () -> Unit) -> Unit)? = null,
    doneIcon: DrawableResource? = Res.drawable.symbol_check,
    beforeDone: () -> Boolean = { true },
    content: @Composable ColumnScope.() -> Unit,
) {
    SheetSurface(title, onDismiss, onDone = { done?.onClick?.invoke() }) { close, finish, closing ->
        val confirm = { if (beforeDone()) finish() }
        if (closeButton) {
            ClosableHeader(title, close)
            content()
            if (done != null) ConfirmButton(done, confirm, closing)
        } else {
            SheetHeader(
                title,
                onDone = done?.let { confirm },
                doneLabel = done?.label.orEmpty(),
                doneEnabled = done?.enabled != false && !closing,
                doneIcon = doneIcon,
                leadingAction = leadingAction?.let { action -> { action(finish) } },
            )
            content()
        }
    }
}

/**
 * The grab handle, the centered [title], [leadingAction] at the start, and at the end, unless
 * [onDone] is null, [doneIcon], which screen readers hear as [doneLabel], such as Save or Create.
 */
@Composable
private fun SheetHeader(
    title: String,
    onDone: (() -> Unit)?,
    doneEnabled: Boolean = true,
    doneLabel: String = "Done",
    doneIcon: DrawableResource? = null,
    leadingAction: (@Composable () -> Unit)? = null,
) {
    Box(Modifier.fillMaxWidth().height(ChoiceSheetTokens.headerHeight)) {
        SheetHandle(Modifier.align(Alignment.TopCenter))
        BetweenActions(
            start = { leadingAction?.invoke() },
            end = {
                if (onDone != null) {
                    SheetHeaderAction(
                        doneLabel,
                        onDone,
                        color = OtusColors.text1,
                        enabled = doneEnabled,
                        icon = doneIcon,
                    )
                }
            },
            modifier = Modifier.matchParentSize(),
        ) {
            val style = LocalTextStyle.current.copy(fontSize = SheetTokens.titleSize, fontWeight = FontWeight.SemiBold)
            FadingText(AnnotatedString(title), Modifier.semantics { heading() }, style)
        }
    }
}

/**
 * [title] in the middle, between [start] and [end] at the two edges. Where the middle would run into
 * one of them, such as beside a worded action at a large text size, the title moves off it, and it
 * fades out where even the room between them is too narrow.
 */
@Composable
private fun BetweenActions(
    start: @Composable () -> Unit,
    end: @Composable () -> Unit,
    modifier: Modifier,
    title: @Composable () -> Unit,
) {
    Layout(contents = listOf(start, title, end), modifier = modifier) { (starts, titles, ends), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val leading = starts.singleOrNull()?.measure(loose)
        val trailing = ends.singleOrNull()?.measure(loose)
        val inset = SheetTokens.inset.roundToPx()
        val from = leading?.width ?: inset
        val to = constraints.maxWidth - (trailing?.width ?: inset)
        val words = titles.single().measure(loose.copy(maxWidth = (to - from).coerceAtLeast(0)))
        val middle = Alignment.CenterHorizontally.align(words.width, constraints.maxWidth, layoutDirection)
        layout(constraints.maxWidth, constraints.maxHeight) {
            val centered = Alignment.CenterVertically
            leading?.placeRelative(0, centered.align(leading.height, constraints.maxHeight))
            words.placeRelative(
                middle.coerceIn(from, (to - words.width).coerceAtLeast(from)),
                centered.align(words.height, constraints.maxHeight),
            )
            trailing?.placeRelative(
                constraints.maxWidth - trailing.width,
                centered.align(trailing.height, constraints.maxHeight),
            )
        }
    }
}

/** The grab handle at the top of a sheet's header, placed by [modifier]. */
@Composable
internal fun SheetHandle(modifier: Modifier = Modifier) {
    Box(
        modifier
            .padding(top = ChoiceSheetTokens.handleTop)
            .size(ChoiceSheetTokens.handleWidth, ChoiceSheetTokens.handleHeight)
            .clip(CircleShape)
            .background(OtusColors.bgLight),
    )
}

/**
 * A button in the sheet header, with a full touch target and the shared press feedback, such as a
 * [SheetFrame] leading action. With an [icon], such as the trash for Delete, it shows only the icon
 * and screen readers hear [label]; without one, the label in [color].
 */
@Composable
public fun SheetHeaderAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = OtusColors.text1,
    enabled: Boolean = true,
    icon: DrawableResource? = null,
) {
    if (icon == null) {
        TextAction(label, onClick, SheetTokens.inset, modifier, color, enabled)
    } else {
        IconButton(
            label,
            onClick,
            modifier.padding(horizontal = SheetTokens.headerIconInset),
            enabled,
            IconButtonLook.Bare,
        ) {
            Symbol(icon)
        }
    }
}

@Composable
private fun ClosableHeader(
    title: String,
    onClose: () -> Unit,
) {
    Box(Modifier.fillMaxWidth()) {
        SheetHandle(Modifier.align(Alignment.TopCenter))
        Row(
            Modifier.fillMaxWidth().padding(
                start = SheetTokens.inset,
                top = SheetTokens.gap,
                end = Spacing.iconGap,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                Modifier.weight(1f).semantics { heading() },
                fontSize = SheetTokens.titleSize,
                fontWeight = FontWeight.SemiBold,
            )
            IconButton("Close", onClose, look = IconButtonLook.Plain) { Symbol(Res.drawable.symbol_close) }
        }
    }
}

@Composable
private fun ConfirmButton(
    confirm: UiAction,
    done: () -> Unit,
    closing: Boolean,
) {
    ActionButton(
        confirm.label,
        done,
        Modifier.fillMaxWidth().padding(SheetTokens.inset),
        primary = true,
        enabled = confirm.enabled && !closing,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap * 2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val icon = confirm.symbol
            if (icon != null) Symbol(icon)
            Text(confirm.label, color = if (confirm.enabled) OtusColors.text1 else OtusColors.text3)
        }
    }
}
