package com.otusfoss.core.designsystem.shared.overlays.elements

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/** A sheet's side inset, for a part that does not run edge to edge, such as a caption or a field. */
public fun Modifier.sheetInset(): Modifier = padding(horizontal = SheetTokens.inset)

/**
 * A sheet's side inset for a settings row, which already insets its own text: the row's text and
 * hairline then line up with the parts under [sheetInset].
 */
public fun Modifier.sheetRowInset(): Modifier = padding(horizontal = SheetTokens.inset - PageTokens.textInset)

/** A sheet's side inset for a filled control as wide as the sheet, such as its search field. */
public fun Modifier.sheetControlInset(): Modifier = padding(horizontal = PageTokens.floatInset)

/**
 * The room around an [InputField][com.otusfoss.core.designsystem.shared.input.elements.InputField] in a
 * sheet, whose label and text stand further in than its fill.
 */
public fun Modifier.sheetFieldInset(): Modifier =
    padding(horizontal = PageTokens.floatInset).padding(top = SheetTokens.fieldTop, bottom = SheetTokens.fieldBottom)

/** A sheet body's inset at the sides and above the sheet's bottom edge. */
public fun Modifier.sheetBodyInset(): Modifier =
    padding(start = SheetTokens.inset, end = SheetTokens.inset, bottom = SheetTokens.inset)
