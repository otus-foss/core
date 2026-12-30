package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LocalContentColor
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.LeadingSymbol
import com.otusfoss.core.designsystem.shared.controls.elements.LocalIconTint
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.feedback.components.InfoText
import com.otusfoss.core.designsystem.shared.feedback.components.InfoTip
import com.otusfoss.core.designsystem.shared.folders.elements.FolderColorSwatch
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFootnote
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonText
import com.otusfoss.core.designsystem.shared.people.components.SilentAvatarStack
import com.otusfoss.core.designsystem.shared.rows.elements.nestIndent
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.ChoiceSheetTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.PickTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.typography.AppFont
import com.otusfoss.core.designsystem.theme.typography.LocalAppFont
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * A bottom sheet that picks one of [choices], in rows across the sheet with a check at the end of the
 * selected one. Choosing an option applies it through [onSelect] at once and moves the check; Done,
 * the scrim, Back, or dragging the sheet down closes it. With [saveOnDone], choosing only moves the
 * check, and Done applies the picked option. [row] says how each option reads, and [footnote] explains
 * the choice in `text2` below the options. A long list gets a [search] field, which that text fills
 * while it is empty and which narrows the options by their labels. [info] puts an [InfoTip] at the
 * header's start, whose explanation opens as a page of this sheet. It takes the place of a back arrow,
 * so a sheet that is itself a page leaves it out. Sheets that an option opens go in [pages], so they
 * become pages of this one.
 */
@Composable
public fun <T> ChoiceSheet(
    title: String,
    choices: ChoiceOptions<T>,
    row: (T) -> ChoiceRow,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    footnote: String? = null,
    saveOnDone: SaveOnDone<T>? = null,
    search: String? = null,
    info: InfoText? = null,
    pages: @Composable () -> Unit = {},
) {
    var query by rememberSaveable { mutableStateOf("") }
    val options = choices.ordered.filter { query.isBlank() || row(it).label.contains(query.trim(), ignoreCase = true) }
    // Held as the option, so options that change while the sheet is open never move the pick to another row.
    var held by rememberSaveable(stateSaver = positionSaver(choices)) { mutableStateOf(choices.selected) }
    val picked = if (saveOnDone == null || held !in choices.options) choices.selected else held
    val done =
        if (saveOnDone == null) {
            UiAction("Done", onClick = onDismiss)
        } else {
            UiAction(
                "Done",
                enabled = saveOnDone.enabled(picked),
                onClick = {
                    onSelect(picked)
                    onDismiss()
                },
            )
        }
    // Inset as a header icon, so the back arrow of the page it opens takes exactly its place.
    val help: (@Composable (() -> Unit) -> Unit)? =
        info?.let { text -> { InfoTip(text, Modifier.padding(horizontal = SheetTokens.headerIconInset)) } }
    SheetFrame(title, onDismiss, done = done, leadingAction = help) {
        if (search != null) {
            PickerSearch(query, { query = it }, search, Modifier.padding(horizontal = PageTokens.floatInset))
        }
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = SheetTokens.inset)
                .selectableGroup(),
        ) {
            ChoiceList(options, picked, row) { option ->
                if (saveOnDone == null) onSelect(option) else held = option
            }
            if (options.isEmpty()) SheetFootnote("Nothing matches.")
            val below = saveOnDone?.below
            if (below != null || footnote != null) {
                Column(
                    Modifier.sheetInset().padding(top = ChoiceSheetTokens.belowGap),
                    verticalArrangement = Arrangement.spacedBy(ChoiceSheetTokens.belowGap),
                ) {
                    below?.invoke(this, picked)
                    if (footnote != null) {
                        Text(
                            footnote,
                            color = OtusColors.text2,
                            fontSize = SettingTokens.descriptionSize,
                            lineHeight = SettingTokens.descriptionLineHeight,
                        )
                    }
                }
            }
        }
        pages()
    }
}

/** Saves an option as its position in [choices], since an option of any type might not be saveable itself. */
private fun <T> positionSaver(choices: ChoiceOptions<T>): Saver<T, Int> =
    Saver(
        save = { choices.options.indexOf(it) },
        restore = { choices.options.getOrElse(it) { choices.selected } },
    )

/**
 * A [ChoiceSheet] that applies on Done: Done is [enabled] for the picked option, and [below] shows
 * under the options for it, such as a field the option needs.
 */
public class SaveOnDone<T>(
    public val enabled: (T) -> Boolean = { true },
    public val below: (@Composable ColumnScope.(T) -> Unit)? = null,
)

/**
 * How one [ChoiceSheet] option reads: [label] over an optional `text2` [detail], after [icon]. A
 * [person] named in the label gets their avatar before the name, as in [PersonText]. A [keyword]
 * goes before the label instead, such as "From" before an address. [iconTint]
 * colors the icon, such as a folder's color. A [swatch] is a dot of that color before the
 * label; screen readers hear only the label. A [font] draws the row's text in that font, so a font
 * picker shows each option as it looks. [indent] steps the row in by that many
 * levels, under the option it belongs to, and [action] adds a button at the end. [avatars] stand for the
 * accounts an option covers, side by side before the label; the labels of all such options line up.
 * An option that [opens] another choice before it applies, such as a folder's, ends in a
 * chevron until it is chosen.
 */
public data class ChoiceRow(
    val label: String,
    val detail: String? = null,
    val icon: DrawableResource? = null,
    val person: NamedAvatar? = null,
    val keyword: String? = null,
    val iconTint: Color? = null,
    val swatch: FolderColor? = null,
    val font: AppFont? = null,
    val indent: Int = 0,
    val action: ChoiceAction? = null,
    val avatars: List<ChipAvatar> = emptyList(),
    val opens: Boolean = false,
)

/**
 * A button at the end of a [ChoiceRow] that does something other than choosing the option, such as
 * showing a color's steps. [description] is what screen readers hear, and [on] shows it in the
 * accent while what it shows is open.
 */
public data class ChoiceAction(
    val icon: DrawableResource,
    val description: String,
    val on: Boolean,
    val onClick: () -> Unit,
)

@Composable
internal fun ChoiceOption(
    row: ChoiceRow,
    selected: Boolean,
    onClick: () -> Unit,
) {
    PickRowFrame(
        PickMark(selected, style = PickStyle.Check, opens = row.opens),
        onClick,
        Modifier
            .heightIn(min = PickTokens.optionHeight)
            .nestIndent(PageTokens.nestIndent, row.indent),
        leading =
            if (row.icon != null || row.swatch != null || row.avatars.isNotEmpty()) {
                { ChoiceLeading(row) }
            } else {
                null
            },
        trailing = row.action?.let { { ChoiceActionButton(it) } },
        verticalPadding = ChoiceSheetTokens.optionPadding,
    ) {
        if (row.font == null) {
            ChoiceText(row)
        } else {
            CompositionLocalProvider(
                LocalAppFont provides row.font,
            ) { ProvideTextStyle(panelTextStyle()) { ChoiceText(row) } }
        }
    }
}

@Composable
private fun ChoiceLeading(row: ChoiceRow) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(SettingTokens.rowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (row.icon != null) {
            CompositionLocalProvider(LocalIconTint provides row.iconTint) {
                LeadingSymbol(row.icon, SettingTokens.iconSize)
            }
        }
        if (row.swatch != null) FolderColorSwatch(row.swatch, size = Sizes.calendarDot)
        if (row.avatars.isNotEmpty()) ChoiceAvatars(row.avatars)
    }
}

@Composable
private fun ChoiceAvatars(avatars: List<ChipAvatar>) {
    Box(
        Modifier.widthIn(min = ChoiceSheetTokens.avatarColumn).padding(vertical = ChoiceSheetTokens.avatarPadding),
        contentAlignment = Alignment.Center,
    ) {
        SilentAvatarStack(avatars, ChoiceSheetTokens.avatar, overlap = ChoiceSheetTokens.avatarOverlap)
    }
}

@Composable
private fun ChoiceText(row: ChoiceRow) {
    Column(verticalArrangement = Arrangement.spacedBy(SettingTokens.textGap)) {
        if (row.keyword != null) {
            KeywordValue(row.keyword, row.label)
        } else {
            PersonText(
                row.label,
                row.person,
                fontSize = SettingTokens.titleSize,
                lineHeight = SettingTokens.titleLineHeight,
            )
        }
        if (row.detail != null) {
            Text(
                row.detail,
                color = OtusColors.text2,
                fontSize = SettingTokens.descriptionSize,
                lineHeight = SettingTokens.descriptionLineHeight,
            )
        }
    }
}

@Composable
private fun ChoiceActionButton(action: ChoiceAction) {
    val tint by animateColorAsState(
        if (action.on) OtusColors.accentLight else OtusColors.text2,
        motionTween(MotionSpeed.Fast),
    )
    IconButton(action.description, action.onClick, look = IconButtonLook.Bare) {
        CompositionLocalProvider(LocalContentColor provides tint) { Symbol(action.icon) }
    }
}
