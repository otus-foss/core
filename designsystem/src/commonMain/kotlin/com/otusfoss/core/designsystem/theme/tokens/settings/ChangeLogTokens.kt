package com.otusfoss.core.designsystem.theme.tokens.settings

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The lists that say what changed: the room between lines, and a build's or a day's date over its changes. */
internal object ChangeLogTokens {
    val lineGap = 6.dp
    val releaseTitleSize = 18.sp

    /** Above the first build, and above each one after it. */
    val firstReleaseGap = 10.dp
    val releaseGap = 24.dp

    /** Above the button that installs the update. */
    val actionGap = 12.dp
}
