package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.otusfoss.core.designsystem.shared.overlays.elements.Scrim
import com.otusfoss.core.designsystem.theme.LocalMenuDim
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A centered popup over a scrim, with a title. Dismissing changes nothing; the popup's own buttons,
 * such as Cancel, are the way out besides the scrim.
 */
@Composable
internal fun DialogFrame(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    Dialog(onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CompositionLocalProvider(LocalDensity provides density, LocalMenuDim provides null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Scrim("Dismiss $title", visible = 1f, onClick = onDismiss)
                DialogSurface(title, content)
            }
        }
    }
}

@Composable
private fun DialogSurface(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    DialogPanel(
        Modifier
            .safeDrawingPadding()
            .imePadding()
            .padding(SheetTokens.gap)
            .widthIn(max = PageTokens.dialogMaxWidth)
            .fillMaxWidth()
            .semantics { paneTitle = title },
        SmoothCornerShape(SheetTokens.radius),
    ) {
        Text(
            title,
            Modifier.semantics { heading() },
            fontSize = SheetTokens.titleSize,
            fontWeight = FontWeight.SemiBold,
        )
        content()
    }
}

/**
 * The `bgDark` panel of a popup, cut to [shape] with [content] in a
 * column inset and spaced as in a sheet.
 */
@Composable
internal fun DialogPanel(
    modifier: Modifier,
    shape: Shape,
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
                Modifier.padding(SheetTokens.inset),
                verticalArrangement = Arrangement.spacedBy(SheetTokens.gap),
                content = content,
            )
        }
    }
}
