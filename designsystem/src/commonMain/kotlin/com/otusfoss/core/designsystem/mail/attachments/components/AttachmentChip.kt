package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.resources.symbol_close
import com.otusfoss.core.designsystem.resources.symbol_error
import com.otusfoss.core.designsystem.resources.symbol_upload
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.ContextMenu
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.problemColor
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.editing.ComposeTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * A file attached to a message being written: its [name], which fades out where it does not fit,
 * and a [detail] under it such as its size or "Uploading…". The name steps back until the file is
 * [UploadState.Done], and a [UploadState.Failed] one is marked in red. Tapping the chip runs
 * [onRetry], or without one opens [actions] in a [ContextMenu] under it, such as Show in message,
 * when there are any. A long press on a chip with both opens that menu with Retry upload first; ✕
 * runs [onRemove].
 */
@Composable
public fun AttachmentChip(
    name: String,
    detail: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    state: UploadState = UploadState.Done,
    onRetry: (() -> Unit)? = null,
    actions: List<UiAction> = emptyList(),
) {
    val shape = SmoothCornerShape(ComposeTokens.attachmentRadius)
    var open by remember { mutableStateOf(false) }
    var height by remember { mutableIntStateOf(0) }
    val retry = onRetry?.let { UiAction("Retry upload", Res.drawable.symbol_upload, onClick = it) }
    val tap =
        when {
            onRetry != null -> Modifier.retryTaps(onRetry, onMore = { open = true }.takeIf { actions.isNotEmpty() })
            actions.isEmpty() -> Modifier
            else -> Modifier.clickable(onClickLabel = "More options", role = Role.Button) { open = true }
        }
    Row(
        modifier
            .heightIn(min = ComposeTokens.attachmentHeight)
            .widthIn(max = ComposeTokens.attachmentMaxWidth)
            .onSizeChanged { height = it.height }
            .clip(shape)
            .controlSurface(shape)
            .then(tap)
            .semantics(mergeDescendants = true) {
                contentDescription = "$name, $detail"
                // A tap retries, so a screen reader gets the other actions beside it.
                if (onRetry != null) customActions = actions.map { it.spoken() }
            }.padding(start = ComposeTokens.attachmentInset),
        horizontalArrangement = Arrangement.spacedBy(ComposeTokens.attachmentGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChipIcon(state == UploadState.Failed)
        ChipText(name, detail, state, Modifier.weight(1f, fill = false))
        IconButton("Remove $name", onRemove, look = IconButtonLook.Bare) {
            CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                Symbol(Res.drawable.symbol_close, size = ComposeTokens.attachmentRemoveSize)
            }
        }
        if (open) ContextMenu(listOfNotNull(retry) + actions, Offset(0f, height.toFloat())) { open = false }
    }
}

/** A tap runs [onRetry], and a long press [onMore], where there is more to do. */
private fun Modifier.retryTaps(
    onRetry: () -> Unit,
    onMore: (() -> Unit)?,
): Modifier =
    combinedClickable(
        onClickLabel = "Retry upload",
        role = Role.Button,
        onLongClickLabel = onMore?.let { "More options" },
        onLongClick = onMore,
        onClick = onRetry,
    )

private fun UiAction.spoken() =
    CustomAccessibilityAction(label) {
        onClick()
        true
    }

/** The paper clip, which turns into the red mark of a problem once the upload [failed]. */
@Composable
private fun ChipIcon(failed: Boolean) {
    Crossfade(failed, animationSpec = motionTween(MotionSpeed.Fast), label = "Attachment icon") { problem ->
        CompositionLocalProvider(LocalContentColor provides if (problem) problemColor else OtusColors.text1) {
            Symbol(if (problem) Res.drawable.symbol_error else Res.drawable.symbol_attach_file, size = Sizes.iconSize)
        }
    }
}

@Composable
private fun ChipText(
    name: String,
    detail: String,
    state: UploadState,
    modifier: Modifier,
) {
    val nameColor by animateColorAsState(
        if (state == UploadState.Uploading) OtusColors.text2 else OtusColors.text1,
        motionTween(MotionSpeed.Fast),
        label = "Attachment name",
    )
    val detailColor by animateColorAsState(
        if (state == UploadState.Failed) problemColor else OtusColors.text2,
        motionTween(MotionSpeed.Fast),
        label = "Attachment detail",
    )
    Column(modifier) {
        FadingText(name, Modifier, nameColor, ReadTokens.itemTitleSize, lineHeight = ReadTokens.itemTitleLineHeight)
        FadingText(detail, Modifier, detailColor, TypeScale.label, lineHeight = TypeScale.bodyLineHeight)
    }
}
