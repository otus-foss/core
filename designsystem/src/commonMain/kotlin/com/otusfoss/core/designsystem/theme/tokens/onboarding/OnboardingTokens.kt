package com.otusfoss.core.designsystem.theme.tokens.onboarding

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sizes of the first-run steps: the progress segments, the owl, and the large first and last titles. */
public object OnboardingTokens {
    public val segmentHeight: Dp = 4.dp
    public val segmentGap: Dp = 4.dp
    public val progressGap: Dp = 12.dp

    /** Where the progress starts after the chevron, in line with the title of a page. */
    public val progressStart: Dp = 44.dp
    public val owlHeight: Dp = 128.dp
    public val heroInset: Dp = 28.dp
    public val heroGap: Dp = 16.dp
    public val heroBodyGap: Dp = 10.dp
    public val titleSize: TextUnit = 28.sp
    public val titleLineHeight: TextUnit = 34.sp

    /** Above the title of a step, below the progress. */
    public val titleTop: Dp = 16.dp

    /** A line of the last step, which says what one step was answered with. */
    public val answerHeight: Dp = 60.dp

    /** An account another app offers: its row, its avatar, and the room above and below all of them. */
    public val offerHeight: Dp = 60.dp
    public val offerAvatar: Dp = 36.dp
    public val offerPadding: Dp = 6.dp
    public val cardPadding: Dp = 16.dp

    /** The least height of a step at which its footer stays at the bottom while the rest scrolls. */
    public val pinnedFooterFrom: Dp = 320.dp

    /** Between a preset's title, its marks, its settings, and the toggle that shows those. */
    public val presetGap: Dp = 10.dp

    /**
     * A preset's marks: the circle each icon sits in, its icon, the gap to its words and between
     * them, and what is off: its fainter icon and the line across it, that far in from the circle's
     * corners.
     */
    public val markSize: Dp = 48.dp
    public val markIcon: Dp = 22.dp
    public val markGap: Dp = 8.dp
    public val markLineGap: Dp = 2.dp
    public const val MARK_OFF_ALPHA: Float = 0.6f
    public val markStrike: Dp = 2.5.dp
    public val markStrikeInset: Dp = 13.dp

    /**
     * The picture of stacked notifications: the room around the stack, the widest it gets, the
     * app icon on each card, and how far each card behind the front one sits in from its sides and
     * out below it.
     */
    public val stackPadding: Dp = 20.dp
    public val stackRoom: Dp = 48.dp
    public val stackMaxWidth: Dp = 400.dp
    public val stackIcon: Dp = 40.dp
    public val stackInset: Dp = 12.dp
    public val stackStep: Dp = 10.dp

    /** How much of the front card's fill each card further back keeps. */
    public const val STACK_FADE: Float = 0.55f
}
