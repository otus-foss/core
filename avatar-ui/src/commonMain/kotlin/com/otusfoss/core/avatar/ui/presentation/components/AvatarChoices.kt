package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.otusfoss.core.avatar.AvatarColor
import com.otusfoss.core.avatar.MAX_AVATAR_LETTERS
import com.otusfoss.core.avatar.avatarLetters
import com.otusfoss.core.avatar.ui.presentation.AvatarDraft
import com.otusfoss.core.avatar.ui.presentation.AvatarKind
import com.otusfoss.core.avatar.ui.presentation.PhotoSource
import com.otusfoss.core.avatar.ui.presentation.folderColor
import com.otusfoss.core.designsystem.shared.controls.elements.SymbolSwatch
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import com.otusfoss.core.designsystem.shared.input.elements.InputNote
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetFieldInset
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.shared.people.elements.AvatarSymbols
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickRow
import com.otusfoss.core.designsystem.shared.selection.components.PickStyle
import com.otusfoss.core.designsystem.shared.settings.components.ColorSheet
import com.otusfoss.core.designsystem.shared.settings.elements.AddSwatch
import com.otusfoss.core.designsystem.shared.settings.elements.ColorSwatch
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.parseHexColor
import com.otusfoss.core.designsystem.theme.colors.toHex
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens

/**
 * The choices of the draft's kind: where the photo comes from, or the colors and the icons or
 * letters. [domain] names the website whose icon Website icon shows, or is null when each address has
 * its own. Without [onPickPhoto], Your photo is missing, and without [offersWebsite], Website icon.
 */
@Composable
internal fun AvatarChoices(
    draft: AvatarDraft,
    domain: String?,
    onChange: (AvatarDraft) -> Unit,
    onPickPhoto: (() -> Unit)?,
    modifier: Modifier = Modifier,
    offersWebsite: Boolean = true,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap)) {
        if (draft.kind == AvatarKind.Photo) {
            PhotoSources(draft, domain, onChange, onPickPhoto, offersWebsite)
            return@Column
        }
        ColorChoices(draft.color) { onChange(draft.copy(color = it)) }
        if (draft.kind == AvatarKind.Icon) {
            SwatchGrid {
                AvatarSymbols.icons.forEach { (name, symbol) ->
                    SymbolSwatch(symbol, name, name == draft.icon, { onChange(draft.copy(icon = name)) })
                }
            }
        } else {
            InputField(
                "Letters",
                draft.letters,
                { onChange(draft.copy(letters = avatarLetters(it))) },
                note = InputNote("Up to $MAX_AVATAR_LETTERS characters."),
                modifier = Modifier.sheetFieldInset(),
            )
        }
    }
}

@Composable
private fun PhotoSources(
    draft: AvatarDraft,
    domain: String?,
    onChange: (AvatarDraft) -> Unit,
    onPickPhoto: (() -> Unit)?,
    offersWebsite: Boolean,
) {
    Column(Modifier.selectableGroup()) {
        if (onPickPhoto != null) {
            val hasPhoto = draft.photo != null || draft.savedPhoto != null
            PickRow(
                "Your photo",
                if (hasPhoto) "Tap again to choose another." else "Choose one from your photos.",
                PickMark(draft.source == PhotoSource.Upload, style = PickStyle.Check),
                {
                    if (hasPhoto && draft.source != PhotoSource.Upload) {
                        onChange(draft.copy(source = PhotoSource.Upload))
                    } else {
                        onPickPhoto()
                    }
                },
            )
        }
        if (offersWebsite) {
            PickRow(
                "Website icon",
                if (domain != null) "The icon of $domain." else "Each address gets the icon of its own site.",
                PickMark(draft.source == PhotoSource.Website, style = PickStyle.Check),
                { onChange(draft.copy(source = PhotoSource.Website)) },
            )
        }
    }
}

/** Colors or symbols to pick, in as many columns as the sheet has room for. */
@Composable
private fun SwatchGrid(content: @Composable FlowRowScope.() -> Unit) {
    FlowRow(
        Modifier.sheetInset().padding(top = PageTokens.rowGap).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ThemeTokens.swatchGap),
        verticalArrangement = Arrangement.spacedBy(ThemeTokens.swatchGap),
        content = content,
    )
}

/** The preset colors, the custom [color] when it is one, and a swatch that picks a custom color. */
@Composable
private fun ColorChoices(
    color: String,
    onPick: (String) -> Unit,
) {
    var custom by remember { mutableStateOf(false) }
    val customColor = parseHexColor(color)
    SwatchGrid {
        AvatarColor.entries.forEach { preset ->
            val folderColor = preset.folderColor
            val tint = folderColor.tint ?: return@forEach
            ColorSwatch(tint, folderColor.label, preset.id == color, { onPick(preset.id) })
        }
        if (customColor != null) {
            ColorSwatch(customColor, "Custom color $color", selected = true, onClick = { custom = true })
        }
        AddSwatch("Custom color", { custom = true })
    }
    if (custom) {
        val start = customColor ?: AvatarColor.of(color)?.folderColor?.tint ?: OtusColors.accentRegular
        ColorSheet("Custom color", start, { onPick(it.toHex()) }, { custom = false })
    }
}
