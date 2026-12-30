package com.otusfoss.core.settings.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.otusfoss.core.dateformat.formatLongDay
import com.otusfoss.core.designsystem.shared.pages.components.ListSubpage
import com.otusfoss.core.designsystem.shared.settings.components.ChangeLogRelease
import com.otusfoss.core.designsystem.shared.settings.components.changeLog
import com.otusfoss.core.settings.domain.changelogDays
import com.otusfoss.core.settings.presentation.components.LocalDateFormatter
import com.otusfoss.core.settings.presentation.sections
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The page's title, which the app's settings home and search also show. */
public const val CHANGELOG_TITLE: String = "Changelog"

/**
 * Everything that changed in the app, one day after another as the file has them. [read] gives the
 * text of the changelog file the app carries; see
 * [changelogDays][com.otusfoss.core.settings.domain.changelogDays].
 */
@Composable
public fun ChangelogScreen(
    read: suspend () -> String,
    onBack: () -> Unit,
) {
    val dates = LocalDateFormatter.current
    val days by produceState<List<ChangeLogRelease>?>(null, dates) {
        value =
            withContext(Dispatchers.Default) {
                changelogDays(read()).map { day ->
                    val title = dates.formatLongDay(day.date, withYear = true, withWeekday = false)
                    ChangeLogRelease(title, day.changes.sections())
                }
            }
    }
    ListSubpage(CHANGELOG_TITLE, onBack, days?.let { { changeLog(it) } })
}
