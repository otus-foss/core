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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.LeadingSymbol
import com.otusfoss.core.designsystem.shared.controls.elements.LocalIconTint
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.folders.elements.FolderColorSwatch
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetBodyInset
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonText
import com.otusfoss.core.designsystem.shared.rows.components.topHairline
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.ChoiceSheetTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.people.SummaryTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.PickTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens
import com.otusfoss.core.designsystem.theme.typography.AppFont
import com.otusfoss.core.designsystem.theme.typography.LocalAppFont
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * A bottom sheet that picks one of [choices], in rounded groups where the selected row fills with
 * `selectedFill`. Choosing an option applies it through [onSelect] at once and moves the fill;
 * Done, the scrim, Back, or dragging the sheet down closes it. With [saveOnDone], choosing only
 * moves the fill, and Done applies the picked option. [row] says how each option reads, and [footnote]
 * explains the choice in `text2` below the groups.
 *
 * With [PickStyle.Check] as [style], a check ends the selected row in place of the fill, a swatch is
 * a calendar's dot, and Done is a word, so the only check on the sheet is the picked one.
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
    style: PickStyle = PickStyle.Fill,
) {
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
    val doneIcon = Res.drawable.symbol_check.takeIf { style != PickStyle.Check }
    SheetFrame(title, onDismiss, done = done, doneIcon = doneIcon) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .sheetBodyInset()
                // One radio group across the default's group and the rest.
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(ChoiceSheetTokens.groupGap),
        ) {
            ChoiceList(choices.placed, picked, row, style) { option ->
                if (saveOnDone == null) onSelect(option) else held = option
            }
            saveOnDone?.below?.invoke(this, picked)
            if (footnote != null) {
                Text(
                    footnote,
                    Modifier.padding(horizontal = ChoiceSheetTokens.optionPadding),
                    color = OtusColors.text2,
                    fontSize = SheetTokens.detailSize,
                )
            }
        }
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
 * under the groups for it, such as a field the option needs.
 */
public class SaveOnDone<T>(
    public val enabled: (T) -> Boolean = { true },
    public val below: @Composable ColumnScope.(T) -> Unit = {},
)

/**
 * How one [ChoiceSheet] option reads: [label] over an optional `text2` [detail], after [icon]. A
 * [person] named in the label gets their avatar before the name, as in [PersonText]. With a
 * [keyword], the label is a [ValueToken] instead, such as "From" before an address. [iconTint]
 * colors the icon, such as a folder's color. A [swatch] shows a folder color before the label;
 * screen readers hear only the label. A [font] draws the row's text in that font, so a font
 * picker shows each option as it looks. [indent] steps the row and its card in by that many
 * levels, under the option it belongs to, and [action] adds a button at the end.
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
    val indent: Float = 0f,
    val action: ChoiceAction? = null,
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
    mark: PickMark,
    first: Boolean,
    onClick: () -> Unit,
) {
    PickRowFrame(
        mark,
        onClick,
        Modifier.heightIn(min = PickTokens.optionHeight).choiceDivider(first),
        leading =
            if (row.icon != null || row.swatch != null) {
                { ChoiceLeading(row, mark.style) }
            } else {
                null
            },
        trailing = row.action?.let { { ChoiceActionButton(it) } },
        verticalPadding = ChoiceSheetTokens.optionGap,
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
private fun ChoiceLeading(
    row: ChoiceRow,
    style: PickStyle,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(ChoiceSheetTokens.optionGap)) {
        if (row.icon != null) {
            CompositionLocalProvider(LocalIconTint provides row.iconTint) { LeadingSymbol(row.icon) }
        }
        if (row.swatch != null) {
            Box(Modifier.size(ThemeTokens.folderSwatch), contentAlignment = Alignment.Center) {
                val dot = style == PickStyle.Check
                FolderColorSwatch(row.swatch, size = if (dot) Sizes.calendarDot else ThemeTokens.folderSwatch)
            }
        }
    }
}

@Composable
private fun ChoiceText(row: ChoiceRow) {
    val lineGap = if (row.keyword != null) SummaryTokens.avatarGap else SettingTokens.textGap
    Column(verticalArrangement = Arrangement.spacedBy(lineGap)) {
        if (row.keyword != null) {
            ValueToken(row.label, keyword = row.keyword, avatar = row.person?.avatar)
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

internal fun Modifier.choiceDivider(first: Boolean): Modifier =
    if (first) this else topHairline(OtusColors.strokeBgDark)
