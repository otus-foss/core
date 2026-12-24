package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.fadeEdges
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.theme.colors.OtusColors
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
        Column(Modifier.fadeEdges(scroll).verticalScroll(scroll).padding(bottom = SheetTokens.inset)) {
            releases.forEachIndexed { index, release ->
                val gap = if (index == 0) ChangeLogTokens.firstReleaseGap else ChangeLogTokens.releaseGap
                ReleaseTitle(release.title, release === running, Modifier.padding(top = gap))
                ChangeSections(release.sections)
            }
        }
    }
}

@Composable
private fun ReleaseTitle(
    title: String,
    running: Boolean,
    modifier: Modifier,
) {
    Row(
        modifier.fillMaxWidth().sheetInset().semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            Modifier.weight(1f),
            fontSize = ChangeLogTokens.releaseTitleSize,
            fontWeight = FontWeight.SemiBold,
        )
        if (running) Text("Installed", color = OtusColors.text2, fontSize = SettingTokens.descriptionSize)
    }
}
