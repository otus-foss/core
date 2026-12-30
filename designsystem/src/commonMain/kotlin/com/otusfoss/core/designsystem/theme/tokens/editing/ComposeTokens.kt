package com.otusfoss.core.designsystem.theme.tokens.editing

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** The page for writing a message, from the "Write" boards. */
public object ComposeTokens {
    public val recipientRadius: Dp = CornerTokens.chip

    /** Above and below the text of the message. */
    public val bodyInset: Dp = Spacing.xs * 2

    /** The smaller line under an address in a dropdown of addresses. */
    public val detailSize: TextUnit = TypeScale.detail

    /** The formatting row docked above the keyboard. */
    public val formatBarInset: Dp = Spacing.s

    /** Between the row and Send, less than in the action bar, so every format fits on a common phone. */
    public val formatBarGap: Dp = Spacing.s
    public val formatCellWidth: Dp = 44.dp
    public val formatButtonSize: Dp = 40.dp
    public val formatButtonRadius: Dp = formatButtonSize / 2
    public val formatIconSize: Dp = 22.dp

    /** An image in the message body: the box shown while it loads, its narrowest size, and its presets. */
    public val inlineImageLoadingHeight: Dp = 160.dp
    public val inlineImageMinWidth: Dp = 48.dp
    public val inlineImageSmall: Dp = 120.dp
    public val inlineImageMedium: Dp = 200.dp
    public val inlineImageLarge: Dp = 280.dp

    public val imageRadius: Dp = CornerTokens.small
    public val imageProblemIconSize: Dp = 26.dp

    /** The size guides while an image is dragged: how far below it they reach, and the chosen one. */
    public val guideReach: Dp = 24.dp
    public val chosenGuideReach: Dp = 44.dp
    public val guideWidth: Dp = 2.dp
    public val guideLabelHeight: Dp = 32.dp

    /** An attachment chip: the widest it grows before its name fades out, its inset, and its ✕. */
    public val attachmentMaxWidth: Dp = 280.dp
    public val attachmentHeight: Dp = 56.dp
    public val attachmentRadius: Dp = CornerTokens.panel
    public val attachmentInset: Dp = 14.dp
    public val attachmentGap: Dp = 10.dp

    /** Between attachment chips. */
    public val attachmentSpacing: Dp = Spacing.xs * 2
    public val attachmentRemoveSize: Dp = 18.dp

    /** A box of formatted text in a form, before what is written makes it grow. */
    public val textFieldMinHeight: Dp = 160.dp
    public val textFieldInset: Dp = 14.dp
}
