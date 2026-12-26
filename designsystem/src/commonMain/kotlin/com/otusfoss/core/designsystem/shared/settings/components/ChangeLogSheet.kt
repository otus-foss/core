package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.controls.elements.PlainButton
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.fadeEdges
import com.otusfoss.core.designsystem.shared.controls.elements.ownDirection
import com.otusfoss.core.designsystem.shared.controls.elements.wideButtonSize
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetRowInset
import com.otusfoss.core.designsystem.shared.rows.elements.RowCaption
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.ChangeLogTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/**
 * A sheet that lists what changed up to [release], such as a build's date: one captioned [sections]
 * group of lines after another, or that none are listed. Under the list sit the wide accent [action],
 * such as "Install update", and the plain [secondary] one, such as "Changelog". [pages] holds the
 * sheet the secondary action opens, which becomes a page of this one.
 */
@Composable
public fun ChangeLogSheet(
    title: String,
    release: String?,
    sections: List<ChangeLogSection>,
    action: UiAction,
    secondary: UiAction,
    onDismiss: () -> Unit,
    pages: @Composable () -> Unit = {},
) {
    val scroll = rememberScrollState()
    SheetFrame(title, onDismiss) {
        Column(
            Modifier
                .weight(1f, fill = false)
                .fadeEdges(scroll)
                .verticalScroll(scroll)
                .sheetRowInset(),
        ) {
            if (release != null) ChangeLine(release, OtusColors.text2, Modifier.textInset())
            ChangeSections(sections)
        }
        Column(
            Modifier
                .padding(horizontal = PageTokens.floatInset)
                .padding(top = ChangeLogTokens.actionGap, bottom = SheetTokens.inset),
            verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap),
        ) {
            ActionButton(
                action.label,
                action.onClick,
                Modifier.wideButtonSize(),
                primary = true,
                enabled = action.enabled,
            )
            PlainButton(secondary.label, secondary.onClick, enabled = secondary.enabled)
        }
        pages()
    }
}

/** Each of [sections] as a caption over its changes, or a note when there are none. */
@Composable
internal fun ChangeSections(sections: List<ChangeLogSection>) {
    if (sections.isEmpty()) ChangeLine("No changes listed", OtusColors.text2, Modifier.textInset())
    sections.forEach { ChangeSection(it) }
}

@Composable
internal fun ChangeSection(section: ChangeLogSection) {
    Column {
        RowCaption(section.title)
        Column(Modifier.textInset(), verticalArrangement = Arrangement.spacedBy(ChangeLogTokens.lineGap)) {
            section.changes.forEach { ChangeLine(it, OtusColors.text1) }
        }
    }
}

private fun Modifier.textInset() = padding(horizontal = PageTokens.textInset)

@Composable
private fun ChangeLine(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        modifier,
        color = color,
        fontSize = SettingTokens.descriptionSize,
        lineHeight = SettingTokens.descriptionLineHeight,
        style = LocalTextStyle.current.ownDirection(),
    )
}
