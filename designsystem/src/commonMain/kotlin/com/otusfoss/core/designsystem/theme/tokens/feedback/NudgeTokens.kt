package com.otusfoss.core.designsystem.theme.tokens.feedback

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/** A dismissible card above a list that suggests one setting, such as a folder color. */
public object NudgeTokens {
    public val radius: Dp = CornerTokens.surface
    public val padding: Dp = Spacing.xl
    public val iconSize: Dp = 22.dp
    public val closeIconSize: Dp = 18.dp
    public val iconGap: Dp = 14.dp
    public val lineGap: Dp = 2.dp
    public val rowGap: Dp = Spacing.l

    /** The color circles. On a narrow card they move closer together than [swatchGap]. */
    public val swatchSize: Dp = 28.dp
    public val swatchGap: Dp = Spacing.l

    /** Side inset of a nudge inside a list, and its gap to the first row. */
    public val listInset: Dp = PageTokens.floatInset
    public val listGap: Dp = 8.dp
}
