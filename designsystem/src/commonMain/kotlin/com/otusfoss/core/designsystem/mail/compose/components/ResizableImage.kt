package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.zIndex
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_error
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.problemColor
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.editing.ComposeTokens
import com.otusfoss.core.designsystem.theme.tokens.editing.SignatureTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlin.math.abs

/** A named image width, such as Medium at 132 px; [short] labels its guide while dragging. */
public class ImagePreset(
    public val name: String,
    public val width: Dp,
    public val short: String = name.take(1),
)

/**
 * An image's [width], the [presets] an [ImageBar] and the drag guides offer, the [range] its
 * handle drags within, a signature's by default, and [onWidthChange] for a new width.
 */
public class ImageSizing(
    public val width: Dp,
    public val presets: List<ImagePreset>,
    public val range: ClosedRange<Dp> = SignatureTokens.minImageWidth..SignatureTokens.maxImageWidth,
    public val onWidthChange: (Dp) -> Unit,
)

/**
 * An image being written: [painter] draws it, [description] names it aloud, and a [status] such as
 * "Uploading…" shows over its corner. Once the upload [failed], the status takes the image's place.
 */
public class EditableImage(
    public val painter: Painter,
    public val description: String,
    public val status: String? = null,
    public val failed: Boolean = false,
)

/**
 * An [image] being written, such as in a signature or a message, at the sizing's width, keeping
 * its aspect ratio. Tapping it runs [onSelect]; a [selected] image gets an accent outline and a
 * corner handle, and its other controls live in an [ImageBar]. Dragging the handle resizes it
 * within the sizing's range: a guide marks each preset, the width clicks into one within
 * [SignatureTokens.snapDistance] with a haptic tick, and a pill under the guides names it.
 */
@Composable
public fun ResizableImage(
    image: EditableImage,
    sizing: ImageSizing,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val intrinsic = image.painter.intrinsicSize
    val height = sizing.width * (intrinsic.height / intrinsic.width)
    val dragging = remember { mutableStateOf(false) }
    val shape = SmoothCornerShape(ComposeTokens.imageRadius)
    // Above what follows it, which the handle and its guides reach over.
    Box(modifier.zIndex(if (selected) 1f else 0f)) {
        Box(
            Modifier
                .size(sizing.width, height)
                .clip(shape)
                .clickable(onClickLabel = "Select", onClick = onSelect)
                .selectionOutline(selected, shape),
        ) { ImageContent(image) }
        if (dragging.value) SizeGuides(sizing, Modifier.matchParentSize())
        if (selected) ResizeHandle(sizing, dragging, Modifier.align(Alignment.BottomEnd))
        if (dragging.value) SizeLabel(sizing, height, Modifier.align(Alignment.BottomEnd))
    }
}

@Composable
private fun BoxScope.ImageContent(image: EditableImage) {
    val status = image.status
    if (status != null && image.failed) {
        FailedImage(image.description, status, Modifier.matchParentSize())
    } else {
        Image(image.painter, image.description, Modifier.matchParentSize(), contentScale = ContentScale.Fit)
        if (status != null) ImageStatus(status, Modifier.align(Alignment.TopStart))
    }
}

/** What a failed image shows in its place: the red mark of a problem, and [status] saying which. */
@Composable
private fun FailedImage(
    description: String,
    status: String,
    modifier: Modifier,
) {
    Column(
        modifier
            .background(OtusColors.bgDark)
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(Spacing.s, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompositionLocalProvider(LocalContentColor provides problemColor) {
            Symbol(Res.drawable.symbol_error, size = ComposeTokens.imageProblemIconSize)
            Text(
                status,
                style = panelTextStyle(),
                color = LocalContentColor.current,
                fontSize = TypeScale.label,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** A short note over the image's corner, such as "Uploading…". */
@Composable
private fun ImageStatus(
    text: String,
    modifier: Modifier,
) {
    Text(
        text,
        modifier
            .padding(Spacing.iconGap)
            .background(OtusColors.bgDark, CircleShape)
            .padding(horizontal = ControlTokens.chipPadding, vertical = Spacing.iconGap),
        style = panelTextStyle(),
        color = OtusColors.text2,
        fontSize = TypeScale.label,
    )
}

/** A dot on the corner inside a 48 dp touch area; dragging it changes the width while [dragging] is on. */
@Composable
private fun ResizeHandle(
    sizing: ImageSizing,
    dragging: MutableState<Boolean>,
    modifier: Modifier,
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val current by rememberUpdatedState(sizing)
    var dragged by remember { mutableStateOf<Dp?>(null) }
    val endDrag = {
        dragged = null
        dragging.value = false
    }
    // In a right-to-left layout the handle is on the left corner, where outward is leftward.
    val outward = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    Box(
        modifier
            .onCorner()
            .size(Sizes.touchTarget)
            .semantics { contentDescription = "Resize image" }
            .pointerInput(outward) {
                detectDragGestures(
                    onDragStart = { dragging.value = true },
                    onDragEnd = endDrag,
                    onDragCancel = endDrag,
                ) { change, drag ->
                    change.consume()
                    val moved = with(density) { drag.x.toDp() } * outward
                    val raw = ((dragged ?: current.width) + moved).coerceIn(current.range)
                    dragged = raw
                    val width = snapped(raw, current.presets)
                    if (width != current.width && current.presets.any { it.width == width }) {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    }
                    current.onWidthChange(width)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(SignatureTokens.handleSize)
                .background(OtusColors.accentLight, CircleShape),
        )
    }
}

/** Centers the element on the corner it is aligned to and takes no room, so it adds nothing to the image. */
private fun Modifier.onCorner(): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(Constraints())
        layout(0, 0) { placeable.place(-placeable.width / 2, -placeable.height / 2) }
    }

/** [width], or the preset it is within [SignatureTokens.snapDistance] of. */
internal fun snapped(
    width: Dp,
    presets: List<ImagePreset>,
): Dp = presets.firstOrNull { abs((it.width - width).value) <= SignatureTokens.snapDistance.value }?.width ?: width

internal fun Modifier.selectionOutline(
    selected: Boolean,
    shape: Shape,
): Modifier = if (selected) strokeBorder(SignatureTokens.selectionOutline, OtusColors.accentLight, shape) else this
