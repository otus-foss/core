package com.otusfoss.core.designsystem.theme.tokens.overlays

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** The small menu that opens where the user pressed. */
public object MenuTokens {
    public val radius: Dp = CornerTokens.surface
    public val minWidth: Dp = 180.dp
    public val inset: Dp = 4.dp
    public val rowPadding: Dp = Spacing.gutter

    /** The tallest a dropdown grows before its rows scroll. */
    public val dropdownMaxHeight: Dp = 480.dp

    /** The least room below its anchor a dropdown opens into, about three rows, before it may open above. */
    public val dropdownMinRoom: Dp = 160.dp

    /** The widest a dropdown row's end detail grows, such as an address, so its title keeps room. */
    public val detailMaxWidth: Dp = 200.dp

    /** Between a row's icon and its label. */
    public val iconGap: Dp = 12.dp

    /** Between groups of options that no caption sets apart. */
    internal val groupGap: Dp = 8.dp

    /** An options row whose label has a detail under it. */
    internal val detailRowHeight: Dp = 64.dp

    /** A row's smaller second line, such as an option's detail. */
    public val detailSize: TextUnit = TypeScale.label

    /**
     * How far a [com.otusfoss.core.designsystem.shared.actionbar.components.QuickActionBar] sits from the pressed
     * point.
     */
    public val barGap: Dp = 12.dp

    /** The space the menu keeps from the screen edges. */
    public val edge: Dp = 8.dp

    /** The more-options menu under the panel's ⋯ button. */
    public val optionsMenuWidth: Dp = 304.dp
}
