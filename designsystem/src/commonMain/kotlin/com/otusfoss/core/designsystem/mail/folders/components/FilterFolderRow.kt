package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.shared.controls.elements.ChipLabel
import com.otusfoss.core.designsystem.shared.controls.elements.ExpandChevron
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.annotated
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.shared.selection.components.LocalPickRowFill
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickMarkView
import com.otusfoss.core.designsystem.shared.selection.components.PickStyle
import com.otusfoss.core.designsystem.shared.selection.components.pickRowFill
import com.otusfoss.core.designsystem.theme.colors.OtusAlpha
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.FilterTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.PickTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlin.math.max
import kotlin.math.min

/**
 * One folder of a checkable folder tree, as wide as its sheet: the [glyph], the [folder]'s name after its
 * `text3` path, a chevron right after the name when it has subfolders ([expansion] is null for
 * others), and a check circle at the end of a row that fills once ticked. Each depth level indents
 * [FilterTokens.folderIndent], up to [FilterTokens.FOLDER_MAX_DEPTH] levels. [subrow] shows under the row
 * at its subfolders' indent, such as an option for the ticked folder.
 */
@Composable
public fun FilterFolderRow(
    folder: TreeFolder,
    check: FolderCheck,
    onCheck: () -> Unit,
    modifier: Modifier = Modifier,
    expansion: FolderExpansion? = null,
    subrow: (@Composable () -> Unit)? = null,
    glyph: @Composable () -> Unit,
) {
    val depth = folder.depth.coerceIn(0, FilterTokens.FOLDER_MAX_DEPTH - 1)
    val enabled = check != FolderCheck.Included
    val interactions = remember { MutableInteractionSource() }
    val fill by animateColorAsState(
        if (check == FolderCheck.On) OtusColors.selectedFill else Color.Transparent,
        motionTween(MotionSpeed.Fast),
    )
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(PickTokens.rowHeight)
                .folderSemantics(check, folder.depth, expansion)
                .then(if (enabled) Modifier.clickable(interactions, indication = null, onClick = onCheck) else Modifier)
                .pickRowFill(LocalPickRowFill.current, fill, interactions)
                .padding(horizontal = SheetTokens.inset - LocalPickRowFill.current.inset)
                .padding(start = FilterTokens.folderIndent * depth),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PickTokens.leadingGap),
        ) {
            glyph()
            FolderName(
                ChipLabel(folder.name, folder.path).annotated(),
                expansion,
                Modifier.weight(1f),
            )
            Spacer(Modifier.width(Spacing.iconGap))
            Box(Modifier.alpha(if (enabled) 1f else OtusAlpha.DISABLED)) {
                PickMarkView(PickMark(check != FolderCheck.Off, style = PickStyle.CheckCircle))
            }
        }
        subrow?.let { content ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .sheetInset()
                    .padding(start = FilterTokens.folderIndent * (depth + 1)),
            ) { content() }
        }
    }
}

private fun folderState(
    check: FolderCheck,
    depth: Int,
    expansion: FolderExpansion?,
): String =
    listOfNotNull(
        "Level ${depth + 1}",
        when (expansion?.expanded) {
            true -> "expanded"
            false -> "collapsed"
            null -> null
        },
        "included with parent".takeIf { check == FolderCheck.Included },
    ).joinToString(", ")

/**
 * Reads the row as a checkbox, with its state and, for parents, expand and collapse actions. A
 * folder included with its parent has no click action but is not marked disabled, so its expand
 * and collapse actions still reach TalkBack.
 */
private fun Modifier.folderSemantics(
    check: FolderCheck,
    depth: Int,
    expansion: FolderExpansion?,
): Modifier =
    semantics(mergeDescendants = true) {
        role = Role.Checkbox
        toggleableState = if (check == FolderCheck.Off) ToggleableState.Off else ToggleableState.On
        stateDescription = folderState(check, depth, expansion)
        if (expansion?.expanded == false) {
            expand {
                expansion.onChange(true)
                true
            }
        }
        if (expansion?.expanded == true) {
            collapse {
                expansion.onChange(false)
                true
            }
        }
    }

/**
 * The folder's [label], then for parents a chevron flush after it. The name gives up only the
 * chevron's width. A 48 dp tap area for the chevron starts at the name's end, or covers the name's
 * tail when the name fills the row, so it never reaches the check circle. The chevron's turn is the
 * tap's feedback, so it draws no ripple and adds no focus stop; the row carries the actions.
 */
@Composable
private fun FolderName(
    label: AnnotatedString,
    expansion: FolderExpansion?,
    modifier: Modifier,
) {
    val name = @Composable {
        FadingText(label, Modifier, panelTextStyle())
    }
    if (expansion == null) {
        Box(modifier) { name() }
        return
    }
    val latest by rememberUpdatedState(expansion)
    Layout(
        listOf(
            name,
            { ExpandChevron(expansion.expanded, size = FilterTokens.folderChevronSize) },
            {
                Box(
                    Modifier.pointerInput(Unit) {
                        detectTapGestures { latest.onChange(!latest.expanded) }
                    },
                )
            },
        ),
        modifier,
    ) { (nameParts, chevronParts, tapParts), constraints ->
        val gap = Spacing.iconGap.roundToPx()
        val chevron = chevronParts.single().measure(Constraints())
        val text =
            nameParts.single().measure(
                Constraints(maxWidth = (constraints.maxWidth - gap - chevron.width).coerceAtLeast(0)),
            )
        val height =
            if (constraints.hasBoundedHeight) constraints.maxHeight else max(text.height, chevron.height)
        val tapWidth = min(Sizes.touchTarget.roundToPx(), constraints.maxWidth)
        val tap = tapParts.single().measure(Constraints.fixed(tapWidth, height))
        layout(constraints.maxWidth, height) {
            text.placeRelative(0, (height - text.height) / 2)
            chevron.placeRelative(text.width + gap, (height - chevron.height) / 2)
            tap.placeRelative(min(text.width, constraints.maxWidth - tapWidth), 0)
        }
    }
}
