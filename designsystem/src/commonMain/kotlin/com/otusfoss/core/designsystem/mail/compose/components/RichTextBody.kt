package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.mohamedrejeb.richeditor.ui.BasicRichTextEditor
import com.otusfoss.core.designsystem.mail.compose.elements.RichBlock
import com.otusfoss.core.designsystem.mail.compose.elements.RichText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.editing.ComposeTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The borderless editor for [text], below the header lines of a message. It grows with the text
 * and takes taps across the area the caller gives it. [placeholder] shows in `text2` while it is
 * empty. [label] names it to accessibility services, the placeholder unless a label on screen
 * names it otherwise. Links draw in the accent. Each image shows what
 * [images] gives for its `src` between the text around it, a box until it gives one. A tap
 * selects it for an [ImageBar], see [selectedImageSizing]; Backspace at the start of the text
 * after an image removes it. [inset] is the space above and below the text.
 */
@Composable
public fun RichTextBody(
    text: RichText,
    placeholder: String,
    modifier: Modifier = Modifier,
    images: @Composable (source: String) -> EditableImage? = { null },
    label: String = placeholder,
    inset: Dp = ComposeTokens.bodyInset,
) {
    val look = TextLook(placeholder, label, inset)
    val linkColor = OtusColors.accentLight
    val blocks = text.blocks.toList()
    SideEffect { blocks.filterIsInstance<RichBlock.Text>().forEach { it.colorLinks(linkColor) } }
    val only = blocks.singleOrNull() as? RichBlock.Text
    if (only != null) {
        TextBlock(text, only, index = 0, look, modifier)
        return
    }
    Column(modifier.fillMaxWidth()) {
        blocks.forEachIndexed { index, block ->
            key(block) {
                when (block) {
                    is RichBlock.Text -> TextBlock(text, block, index, look, Modifier)
                    is RichBlock.Image -> ImageBlock(text, block, images(block.source))
                }
            }
        }
    }
}

/** Only for a new [color]: setting it rebuilds the text, which takes away the user's selection. */
private fun RichBlock.Text.colorLinks(color: Color) {
    if (state.config.linkColor != color) state.config.linkColor = color
}

/** What the editor shows while empty, what screen readers call it, and the space above and below its text. */
private class TextLook(
    val placeholder: String,
    val label: String,
    val inset: Dp,
)

/** One run of text; the first names the editor and shows the placeholder while all the text is empty. */
@Composable
private fun TextBlock(
    text: RichText,
    block: RichBlock.Text,
    index: Int,
    look: TextLook,
    modifier: Modifier,
) {
    val style = panelTextStyle()
    val focus = remember { FocusRequester() }
    LaunchedEffect(text.focusNext) {
        if (text.focusNext === block) {
            focus.requestFocus()
            text.focusNext = null
        }
    }
    BasicRichTextEditor(
        state = block.state,
        modifier =
            modifier
                .fillMaxWidth()
                .focusRequester(focus)
                .onFocusChanged {
                    if (it.isFocused) {
                        text.active = block
                        text.selected = null
                    }
                }.onPreviewKeyEvent { event ->
                    val backspace = event.key == Key.Backspace && event.type == KeyEventType.KeyDown
                    val atStart = block.state.selection.collapsed && block.state.selection.start == 0
                    val removesImage = backspace && atStart && index > 0
                    if (removesImage) text.images.removeBefore(index)
                    removesImage
                }.semantics { contentDescription = if (index == 0) look.label else "${look.label}, continued" },
        textStyle = style,
        cursorBrush = SolidColor(OtusColors.accentLight),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        decorationBox = { field ->
            Box(Modifier.padding(horizontal = PageTokens.textInset, vertical = look.inset)) {
                if (index == 0 && text.text.isEmpty() && text.images.sources.isEmpty()) {
                    Text(look.placeholder, style = style, color = OtusColors.text2)
                }
                field()
            }
        },
    )
}

/**
 * An image as wide as the text until it is resized; a `bgDark` box until it loads. Tapping it
 * selects it, and the page's [ImageBar] takes over its other controls.
 */
@Composable
private fun ImageBlock(
    text: RichText,
    block: RichBlock.Image,
    image: EditableImage?,
) {
    val focus = LocalFocusManager.current
    BoxWithConstraints(
        Modifier
            .zIndex(if (text.selected === block) 1f else 0f)
            .padding(horizontal = PageTokens.textInset)
            .fillMaxWidth(),
    ) {
        val width = maxWidth
        SideEffect { text.textWidth = width }
        val drawn = image?.takeIf { it.painter.intrinsicSize.isSpecified && it.painter.intrinsicSize.width > 0f }
        if (drawn == null) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(ComposeTokens.inlineImageLoadingHeight)
                    .clip(SmoothCornerShape(ComposeTokens.recipientRadius))
                    .background(OtusColors.bgDark),
            )
        } else {
            ResizableImage(
                drawn,
                text.imageSizing(block.source),
                selected = text.selected === block,
                onSelect = {
                    focus.clearFocus()
                    text.selected = block
                },
            )
        }
    }
}

/** The selected image's sizing for an [ImageBar], or null while no image is selected. */
public fun RichText.selectedImageSizing(): ImageSizing? = images.selected?.let(::imageSizing)

/** Small, Medium, Large, and Full width, which is the text's width and leaves the width unset. */
private fun RichText.imageSizing(source: String): ImageSizing {
    val full = textWidth.coerceAtLeast(ComposeTokens.inlineImageMinWidth)
    return ImageSizing(
        images.width(source)?.coerceAtMost(full) ?: full,
        listOf(
            ImagePreset("Small", ComposeTokens.inlineImageSmall),
            ImagePreset("Medium", ComposeTokens.inlineImageMedium),
            ImagePreset("Large", ComposeTokens.inlineImageLarge),
            ImagePreset("Full", full, short = "Full"),
        ).filter { it.width <= full },
        range = ComposeTokens.inlineImageMinWidth..full,
    ) { images.resize(source, it.takeIf { width -> width < full }) }
}
