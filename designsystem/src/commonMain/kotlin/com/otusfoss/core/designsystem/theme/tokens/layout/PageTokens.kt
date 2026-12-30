package com.otusfoss.core.designsystem.theme.tokens.layout

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/** Layout for pages built from a context panel header and a scrolling body. */
public object PageTokens {
    public val pageInset: Dp = 8.dp
    public val contentInset: Dp = Spacing.gutter

    /** From the screen's sides to what floats over a page, such as the action bar or a lifted row. */
    public val floatInset: Dp = 12.dp

    /** Free-standing text lines up with the text inside full-width rows. */
    public val textInset: Dp = 12.dp
    public val rowGap: Dp = 8.dp

    /** Above a page's large heading, which sets it apart from what comes before. */
    public val headingGap: Dp = 20.dp
    public val captionSize: TextUnit = 14.sp

    /** A text link is one touch target tall. */
    public val linkHeight: Dp = 48.dp

    /** Above a line that stands alone on a page with nothing to list, and beside it. */
    public val emptyNoteTop: Dp = 140.dp
    public val emptyNoteInset: Dp = 28.dp

    /**
     * Where a message or a picture alone on a page rests, from -1 at the top to 1 at the bottom. A
     * little above the middle looks centered.
     */
    public const val CENTER_BIAS: Float = -0.2f

    /** Below this height a window is short, as Android's compact height class has it. */
    public val shortWindow: Dp = 480.dp

    /** Each nesting level of a tree row moves its icon this far toward the trailing edge. */
    public val nestIndent: Dp = Spacing.indent

    /** The line between the two pages while a drag heads from one to the other. */
    public val seamWidth: Dp = 2.dp

    /** How opaque the dimmer of the two pages is while a drag heads from one to the other. */
    public const val TURN_DIM: Float = 0.35f

    /** How far a page's text fades out before a header or bar that floats over it. */
    public val edgeFade: Dp = 24.dp
}
