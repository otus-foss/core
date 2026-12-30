package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.fadeEdges
import com.otusfoss.core.designsystem.shared.controls.elements.ownDirection
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetRowInset
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.ChangeLogTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/**
 * A sheet that lists [releases] one after another, newest first as given: each release's title as a
 * heading, then its changes the way a [ChangeLogSheet] shows them. The one the app runs says
 * "Installed" at the end of its heading, and every release below it is older.
 */
@Composable
public fun ChangeLogHistorySheet(
    title: String,
    releases: List<ChangeLogRelease>,
    onDismiss: () -> Unit,
) {
    val scroll = rememberScrollState()
    val running = releases.firstOrNull { it.installed }
    SheetFrame(title, onDismiss) {
        Column(
            Modifier
                .fadeEdges(scroll)
                .verticalScroll(scroll)
                .sheetRowInset()
                .padding(bottom = SheetTokens.inset),
        ) {
            releases.forEachIndexed { index, release ->
                ReleaseTitle(release.title, first = index == 0, running = release === running)
                ChangeSections(release.sections)
            }
        }
    }
}

/**
 * [releases] as rows of a page's list, such as a
 * [ListSubpage][com.otusfoss.core.designsystem.shared.pages.components.ListSubpage]'s: each one's title
 * and changes as a [ChangeLogHistorySheet] shows them, without saying which one is installed.
 */
public fun LazyListScope.changeLog(releases: List<ChangeLogRelease>) {
    releases.forEachIndexed { index, release ->
        item(contentType = ChangeLogRelease::class) { ReleaseTitle(release.title, first = index == 0) }
        items(release.sections, contentType = { ChangeLogSection::class }) { ChangeSection(it) }
    }
}

@Composable
private fun ReleaseTitle(
    title: String,
    first: Boolean,
    running: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = if (first) ChangeLogTokens.firstReleaseGap else ChangeLogTokens.releaseGap)
            .padding(horizontal = PageTokens.textInset)
            .semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            Modifier.weight(1f),
            fontSize = ChangeLogTokens.releaseTitleSize,
            fontWeight = FontWeight.SemiBold,
            style = LocalTextStyle.current.ownDirection(),
        )
        if (running) Text("Installed", color = OtusColors.text2, fontSize = SettingTokens.descriptionSize)
    }
}
