package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.shared.controls.elements.RowChevron
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * A [SettingRow] that opens a page with [onOpen] and ends in a chevron. Its [description] holds
 * the page's current value or what the page holds, since a chevron row shows no value button.
 * [fadesDescription] works as on [SettingRow]. A [dot] shows the color the page or sheet changes.
 */
@Composable
public fun SettingPageRow(
    title: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: DrawableResource? = null,
    fadesDescription: Boolean = false,
    dot: Color? = null,
) {
    SettingRow(title, onOpen, modifier, description, icon, fadesDescription = fadesDescription) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SettingTokens.dotGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (dot != null) ColorDot(dot)
            RowChevron()
        }
    }
}

/** The room above a row that starts a group of its own, which no title or line sets apart. */
public fun Modifier.settingGroupGap(): Modifier = padding(top = SettingTokens.groupGap)

/** [color] with an outline, since it may be the page's own. */
@Composable
private fun ColorDot(color: Color) {
    Box(
        Modifier
            .size(ThemeTokens.colorDot)
            .background(color, CircleShape)
            .border(Sizes.borderWidth, OtusColors.text3, CircleShape),
    )
}
