package com.otusfoss.core.designsystem.shared.rows.elements

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.CaptionTokens

/**
 * A `text2` caption over a few rows, such as a contact's addresses. A caption over a part of a long
 * list is a bold [ListCaption] instead.
 */
@Composable
public fun RowCaption(
    text: String,
    modifier: Modifier = Modifier,
) {
    RowCaptionText(
        text,
        modifier.padding(top = CaptionTokens.sectionTop, bottom = CaptionTokens.sectionBottom),
        FontWeight.Normal,
    )
}

/** A bold `text2` caption over a part of a long list, such as a letter in a list of people. */
@Composable
public fun ListCaption(
    text: String,
    modifier: Modifier = Modifier,
) {
    RowCaptionText(
        text,
        modifier.padding(top = CaptionTokens.listTop, bottom = CaptionTokens.listBottom),
        FontWeight.SemiBold,
    )
}

/** A `text2` caption over a control in a first-run step, close to it so the step fits on one screen. */
@Composable
public fun StepCaption(text: String) {
    RowCaptionText(text, Modifier.padding(bottom = CaptionTokens.stepBottom), FontWeight.Normal)
}

@Composable
private fun RowCaptionText(
    text: String,
    modifier: Modifier,
    weight: FontWeight,
) {
    FadingText(
        text,
        modifier.fillMaxWidth().padding(horizontal = PageTokens.textInset).semantics { heading() },
        OtusColors.text2,
        PageTokens.captionSize,
        weight,
        lineHeight = CaptionTokens.lineHeight,
    )
}
