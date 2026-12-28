package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.otusfoss.core.designsystem.shared.controls.elements.fadeEdges
import com.otusfoss.core.designsystem.shared.overlays.elements.Scrim
import com.otusfoss.core.designsystem.theme.LocalMenuDim
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.DialogTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle

/**
 * A centered popup over a scrim, with a title. Dismissing changes nothing; the popup's own buttons,
 * such as Cancel, are the way out besides the scrim. The [title] and [content] scroll where they do
 * not fit, while the [buttons] under them stay.
 */
@Composable
internal fun DialogFrame(
    title: String,
    onDismiss: () -> Unit,
    buttons: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    Dialog(onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CompositionLocalProvider(LocalDensity provides density, LocalMenuDim provides null) {
            UndimmedWindow()
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Scrim("Dismiss $title", visible = 1f, onClick = onDismiss)
                DialogSurface(title, buttons, content)
            }
        }
    }
}

@Composable
private fun DialogSurface(
    title: String,
    buttons: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    DialogPanel(
        Modifier
            .safeDrawingPadding()
            .imePadding()
            .padding(DialogTokens.margin)
            .widthIn(max = DialogTokens.maxWidth)
            .fillMaxWidth()
            .semantics { paneTitle = title },
        SmoothCornerShape(SheetTokens.radius),
        PaddingValues(SheetTokens.inset, DialogTokens.top, SheetTokens.inset, SheetTokens.inset),
        DialogTokens.textGap,
    ) {
        val scroll = rememberScrollState()
        Column(
            Modifier.weight(1f, fill = false).fadeEdges(scroll).verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(DialogTokens.textGap),
        ) {
            Text(
                title,
                Modifier.semantics { heading() },
                fontWeight = FontWeight.SemiBold,
                style = wholeLineStyle(SheetTokens.titleSize, TypeScale.titleLineHeight),
            )
            content()
        }
        buttons()
    }
}

/**
 * The `bgDark` panel of a popup, cut to [shape], with [content] in a column inset by [padding] and
 * spaced by [gap], as in a sheet by default.
 */
@Composable
internal fun DialogPanel(
    modifier: Modifier,
    shape: Shape,
    padding: PaddingValues = PaddingValues(SheetTokens.inset),
    gap: Dp = SheetTokens.gap,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier,
        shape = shape,
        color = OtusColors.bgDark,
        contentColor = OtusColors.text1,
        border = BorderStroke(Sizes.borderWidth, OtusColors.surfaceEdge),
    ) {
        CompositionLocalProvider(LocalOnSurface provides true, LocalTextStyle provides panelTextStyle()) {
            Column(
                Modifier.padding(padding),
                verticalArrangement = Arrangement.spacedBy(gap),
                content = content,
            )
        }
    }
}
