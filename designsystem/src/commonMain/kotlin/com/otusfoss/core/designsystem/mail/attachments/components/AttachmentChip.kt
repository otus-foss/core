package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.resources.symbol_close
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.ContextMenu
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.editing.ComposeTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A file attached to a message being written: its [name], which fades out where it does not fit,
 * and a [detail] under it such as its size or "Uploading…". Tapping the chip opens [actions] in a
 * [ContextMenu] under it, such as Retry or Show in message, when there are any; ✕ runs [onRemove].
 */
@Composable
public fun AttachmentChip(
    name: String,
    detail: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    actions: List<UiAction> = emptyList(),
) {
    val shape = SmoothCornerShape(ComposeTokens.recipientRadius)
    var open by remember { mutableStateOf(false) }
    var height by remember { mutableIntStateOf(0) }
    val opensMenu =
        if (actions.isEmpty()) {
            Modifier
        } else {
            Modifier.clickable(onClickLabel = "More options", role = Role.Button) { open = true }
        }
    Row(
        modifier
            .heightIn(min = Sizes.touchTarget)
            .widthIn(max = ComposeTokens.attachmentMaxWidth)
            .onSizeChanged { height = it.height }
            .strokeBorder(Sizes.borderWidth, OtusColors.bgLight, shape)
            .then(opensMenu)
            .semantics(mergeDescendants = true) { contentDescription = "$name, $detail" }
            .padding(start = ControlTokens.chipPadding),
        horizontalArrangement = Arrangement.spacedBy(Spacing.inlineGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
            Symbol(Res.drawable.symbol_attach_file)
        }
        Column(Modifier.weight(1f, fill = false)) {
            FadingText(name, Modifier, Color.Unspecified, TextUnit.Unspecified)
            Text(
                detail,
                style = panelTextStyle(),
                color = OtusColors.text3,
                fontSize = ComposeTokens.detailSize,
                maxLines = 1,
            )
        }
        IconButton("Remove $name", onRemove, look = IconButtonLook.Plain) {
            Symbol(Res.drawable.symbol_close, size = Sizes.iconSize)
        }
        if (open) ContextMenu(actions, Offset(0f, height.toFloat())) { open = false }
    }
}
