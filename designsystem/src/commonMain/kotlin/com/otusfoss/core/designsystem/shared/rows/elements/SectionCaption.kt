package com.otusfoss.core.designsystem.shared.rows.elements

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens

/**
 * A `text2` caption over a group of rows that does not collapse, such as "Folders" in the sidebar
 * or "Pinned" in a sheet. [action], such as an icon button that adds a row, sits at the end.
 */
@Composable
public fun SectionCaption(
    text: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = Sizes.touchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FadingText(
            text,
            Modifier
                .weight(1f)
                .padding(horizontal = SidebarTokens.entryPadding)
                .semantics { heading() },
            OtusColors.text2,
            SidebarTokens.detailSize,
            lineHeight = SidebarTokens.detailLineHeight,
        )
        action?.invoke()
    }
}
