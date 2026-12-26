package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_left
import com.otusfoss.core.designsystem.shared.controls.elements.FittingText
import com.otusfoss.core.designsystem.shared.controls.elements.GrabHandle
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.TextAction
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.ChoiceSheetTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * A modal sheet that slides up from the bottom edge, titled [title]. Its [done] action, the scrim,
 * Back, and swiping down anywhere on it all slide it away; then [done] runs its action and the
 * others run [onDismiss]. The title is centered under the grab handle, and [done] is its label at
 * the header's end, such as Done, Save, or "Add 2", with [leadingAction] opposite it on the same
 * slide-away-then-done path. A tap on [done] first asks [beforeDone], and the sheet stays while that is
 * false, such as when what it saves could not be saved. A sheet whose [content] ends in buttons of its
 * own has no [done]. The sheet is as tall as its content, up to most of the
 * screen; content with a weighted child fills that height. The keyboard lifts the content, and the
 * sheet never gets shorter than it has been, so its top stays put when the keyboard closes. A sheet
 * opened from this one's content becomes a page of it: the content cross-fades with a blur and the
 * height moves to fit, and Back or its own close returns to this content. Such a page starts with a
 * back arrow, unless it has a [leadingAction]. Without [showsTitle], the
 * content names the sheet larger than the header could, as a person's sheet does below their avatar.
 * With no title and no action, only the grab handle is above the content.
 */
@Composable
public fun SheetFrame(
    title: String,
    onDismiss: () -> Unit,
    done: UiAction? = UiAction("Done", onClick = onDismiss),
    leadingAction: (@Composable (done: () -> Unit) -> Unit)? = null,
    beforeDone: () -> Boolean = { true },
    showsTitle: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val isPage = LocalSheetPages.current != null
    SheetSurface(title, onDismiss, onDone = { done?.onClick?.invoke() }) { close, finish, closing ->
        val hasAction = done != null || leadingAction != null || isPage
        if (showsTitle || hasAction) {
            SheetHeader(
                title.takeIf { showsTitle },
                start = {
                    when {
                        leadingAction != null -> leadingAction(finish)
                        isPage -> SheetHeaderAction("Back", close, icon = Res.drawable.symbol_chevron_left)
                    }
                },
                end = {
                    if (done != null) {
                        val enabled = done.enabled && !closing
                        SheetHeaderAction(done.label, { if (beforeDone()) finish() }, enabled = enabled)
                    }
                },
            )
        } else {
            HandleRow()
            Spacer(Modifier.height(SheetTokens.gap))
        }
        content()
    }
}

/** The grab handle over the centered [title], if it has one, between the actions [start] and [end]. */
@Composable
private fun SheetHeader(
    title: String?,
    start: @Composable () -> Unit,
    end: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        HandleRow()
        BesideActions(start, end) {
            FittingText(
                title.orEmpty(),
                LocalTextStyle.current.copy(fontSize = SheetTokens.titleSize, fontWeight = FontWeight.SemiBold),
                Modifier.semantics { heading() },
            )
        }
    }
}

@Composable
private fun HandleRow() {
    Box(Modifier.fillMaxWidth().height(ChoiceSheetTokens.handleRowHeight), Alignment.TopCenter) { SheetHandle() }
}

/**
 * Centers [title] in the header between the actions [start] and [end]. A title too wide for that, such
 * as at a large text size, moves toward the shorter one, and never runs into either.
 */
@Composable
private fun BesideActions(
    start: @Composable () -> Unit,
    end: @Composable () -> Unit,
    title: @Composable () -> Unit,
) {
    Layout(
        listOf(start, title, end),
        Modifier.fillMaxWidth().height(ChoiceSheetTokens.headerHeight),
    ) { (starts, titles, ends), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val first = starts.firstOrNull()?.measure(loose)
        val last = ends.firstOrNull()?.measure(loose)
        val inset = SheetTokens.inset.roundToPx()
        val left = first?.width ?: inset
        val right = constraints.maxWidth - (last?.width ?: inset)
        val text = titles.first().measure(loose.copy(maxWidth = (right - left).coerceAtLeast(0)))
        val middle = { height: Int -> Alignment.CenterVertically.align(height, constraints.maxHeight) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            first?.placeRelative(0, middle(first.height))
            val centered = Alignment.CenterHorizontally.align(text.width, constraints.maxWidth, layoutDirection)
            text.placeRelative(centered.coerceAtMost(right - text.width).coerceAtLeast(left), middle(text.height))
            last?.placeRelative(right, middle(last.height))
        }
    }
}

/** The grab handle at the top of a sheet, placed by [modifier]. */
@Composable
internal fun SheetHandle(modifier: Modifier = Modifier) {
    GrabHandle(modifier.padding(top = PanelTokens.handleTop))
}

/**
 * A button in the sheet header, with a full touch target and the shared press feedback, such as a
 * [SheetFrame] leading action. With an [icon], such as the trash for Delete, it shows only the icon
 * and screen readers hear [label]; without one, the label in [color], and in medium weight if [strong].
 */
@Composable
public fun SheetHeaderAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = OtusColors.accentLight,
    enabled: Boolean = true,
    icon: DrawableResource? = null,
    strong: Boolean = true,
) {
    if (icon == null) {
        TextAction(label, onClick, SheetTokens.inset, modifier, color, enabled, strong)
    } else {
        IconButton(
            label,
            onClick,
            modifier.padding(horizontal = SheetTokens.headerIconInset),
            enabled,
            IconButtonLook.Bare,
        ) {
            Symbol(icon, mirrorInRtl = icon == Res.drawable.symbol_chevron_left)
        }
    }
}
