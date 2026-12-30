package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.theme.tokens.rows.DetailRowTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle

/** One row of [DetailRows]: a short [label], such as "Repeat", and the [content] beside it. */
public class DetailLine(
    public val label: String,
    public val content: @Composable () -> Unit,
) {
    /** A row that says [value], which wraps, so a long address can be read in full. */
    public constructor(label: String, value: String) : this(label, { DetailText(value) })
}

@Composable
private fun DetailText(value: String) {
    Text(
        value,
        Modifier.fillMaxWidth().padding(vertical = DetailRowTokens.textPadding),
        style = wholeLineStyle(TypeScale.body, DetailRowTokens.textLineHeight),
    )
}
