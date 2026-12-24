package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * [text] on one line, for a place that can't grow with the system's text size. Text too large for it
 * shrinks until it fits, down to the default text size, and fades out where even that is too wide.
 */
@Composable
internal fun FittingText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    val default =
        with(LocalDensity.current) {
            style.fontSize.value.dp
                .toSp()
        }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null, referentialEqualityPolicy()) }
    BasicText(
        text,
        modifier.fadeHidden { layout },
        style.copy(color = style.color.takeOrElse { LocalContentColor.current }),
        onTextLayout = { layout = it },
        overflow = TextOverflow.Visible,
        softWrap = false,
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = default, maxFontSize = style.fontSize),
    )
}
