package com.otusfoss.core.designsystem.theme.tokens.people

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/** What a sheet acts on: an avatar beside two lines, the second of which may name people. */
public object SummaryTokens {
    /** The avatar before the lines, and the gap after it. */
    public val leadingSize: Dp = 40.dp
    internal val gap: Dp = 14.dp

    /** The people line: small avatars, each before its name. */
    internal val avatarSize: Dp = Sizes.iconSize
    internal val avatarGap: Dp = 6.dp
    internal val personGap: Dp = 12.dp

    /** People shown by name; the rest are counted as "+N". */
    internal const val PEOPLE_LIMIT: Int = 3
}
