package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.otusfoss.core.designsystem.shared.overlays.components.DialogPanel
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens

@Composable
internal fun DatePickerDialog(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    Dialog(onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CompositionLocalProvider(LocalDensity provides density) {
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), Alignment.BottomCenter) {
                val pickerHeight =
                    maxOf(
                        CalendarTokens.pickerMinHeight,
                        maxHeight * CalendarTokens.PICKER_HEIGHT_FRACTION,
                    ).coerceAtMost(maxHeight)
                Box(
                    Modifier.matchParentSize().clickable(
                        remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
                )
                DialogPanel(
                    Modifier
                        .widthIn(max = SheetTokens.maxWidth)
                        .fillMaxWidth()
                        .height(pickerHeight),
                    SmoothCornerShape(topStart = SheetTokens.radius, topEnd = SheetTokens.radius),
                    content = content,
                )
            }
        }
    }
}
