package com.otusfoss.core.designsystem.theme.tokens.overlays

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/** The bottom action bar: a group of secondary icons beside a shell holding the primary action. */
public object ActionBarTokens {
    /** Height of the group and the minimum height of the shell; large text may grow the shell. */
    public val height: Dp = 62.dp

    /** Width of the primary action while a context fills the rest of the shell. */
    public val collapsedActionWidth: Dp = height

    /** Distance from the bottom of the screen, and from its sides. */
    public val barInset: Dp = PageTokens.pageInset
    public val barSide: Dp = PageTokens.floatInset
    public val gap: Dp = 8.dp

    /** How far above the bar the page starts to fade out. It is gone where the bar begins. */
    internal val fadeAbove: Dp = 48.dp

    /** Half the collapsed action, so the action's end keeps its shape as it collapses to a circle. */
    public val radius: Dp = collapsedActionWidth / 2
    public val groupPadding: Dp = 7.dp
    public val slotGap: Dp = 2.dp

    /** Beside the word of an action without a symbol, inside its 48 dp target. */
    public val wordInset: Dp = 12.dp
    public val symbolSize: Dp = 22.dp

    /** Labelled tabs in place of the icon group: the inset around them, the gap between them, and each tab's size. */
    public val tabPadding: Dp = 6.dp
    public val tabSpacing: Dp = 2.dp
    public val tabWidth: Dp = 54.dp
    public val tabHeight: Dp = 50.dp
    public val tabSymbolSize: Dp = 22.dp
    public val tabGap: Dp = 1.dp
    public val tabLine: TextUnit = 16.sp
    public val tabLabelInset: Dp = 2.dp
    public val tabVerticalInset: Dp = 4.dp

    /** The dashed circle of an empty slot, inside its 48 dp target, and the plus inside it. */
    public val addSlotSize: Dp = 36.dp
    public val addSymbolSize: Dp = 20.dp

    /** Where the no-context label starts inside the action, and the room it leaves its symbol at the end. */
    public val labelInset: Dp = 22.dp
    public val labelEnd: Dp = (collapsedActionWidth + symbolSize) / 2 + Spacing.xs
    public val contextInset: Dp = 12.dp
    public val tokenSize: Dp = 36.dp
    public val tokenGap: Dp = 10.dp
    public val tokenOverlap: Dp = 12.dp

    /** How far two people's avatars overlap, less than an avatar and a count, so both faces show. */
    public val pairOverlap: Dp = 6.dp
    public val tokenRing: Dp = 2.dp
    public val dateRadius: Dp = CornerTokens.chip
    public val titleSize: TextUnit = 16.sp
    public val titleLineHeight: TextUnit = 22.sp
    public val subtitleSize: TextUnit = 14.sp
    public val dateMonthSize: TextUnit = 9.sp
    public val dateDaySize: TextUnit = 16.sp

    /** A strip above the bar: a notice with a button, and a summary, which is a button itself. */
    public val noticeHeight: Dp = 52.dp
    public val noticeRadius: Dp = CornerTokens.large
    public val summaryRadius: Dp = CornerTokens.page
    public val noticeStart: Dp = Spacing.xl
    public val summaryStart: Dp = 18.dp
    public val noticeGap: Dp = Spacing.l
    public val summaryChevronSize: Dp = 16.dp

    /** Around the word of a notice's button, and after it. */
    public val noticeActionInset: Dp = 8.dp

    /** Share of the width animation after which the context fades in, and before which the label fades out. */
    public const val CONTEXT_FADE_START: Float = 0.4f
}
