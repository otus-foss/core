package com.otusfoss.core.designsystem.shared.pages.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.rows.components.LoadingRows
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/**
 * A [Subpage] for very many [rows], which composes only the ones in view. While [rows] is null they
 * still load, and [LoadingRows] hold their place.
 */
@Composable
public fun ListSubpage(
    title: String,
    onBack: () -> Unit,
    rows: (LazyListScope.() -> Unit)?,
) {
    val header = subpageHeader(title, onBack)
    PageLayout(header) {
        // The list waits for its rows, because an empty one would forget where a recreated page was.
        if (rows == null) {
            PageBody(header, scrolls = false) { LoadingRows() }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding =
                    pageSidePadding() + PaddingValues(top = header.contentTop, bottom = PageTokens.contentInset),
                content = rows,
            )
        }
    }
}
