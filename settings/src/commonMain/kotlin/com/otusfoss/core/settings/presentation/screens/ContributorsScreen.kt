package com.otusfoss.core.settings.presentation.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_cloud_off
import com.otusfoss.core.designsystem.shared.feedback.components.EmptyState
import com.otusfoss.core.designsystem.shared.pages.components.Subpage
import com.otusfoss.core.designsystem.shared.pages.components.pageCardInset
import com.otusfoss.core.designsystem.shared.pages.components.scrollAsPage
import com.otusfoss.core.designsystem.shared.people.components.LoadingBubbles
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.settings.presentation.ContributorsContent
import com.otusfoss.core.settings.presentation.ContributorsState
import com.otusfoss.core.settings.presentation.components.ContributorBubbles
import com.otusfoss.core.settings.presentation.components.ContributorSheet

/** The title of the page, and of the row that opens it. */
public const val CONTRIBUTORS_TITLE: String = "Contributors"

/**
 * Everyone who contributed to Otus, as faces around the one with the most contributions. A tap on a face
 * opens a sheet with their name, their contributions, and their GitHub profile.
 */
@Composable
public fun ContributorsScreen(
    state: ContributorsState,
    onBack: () -> Unit,
) {
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(state) { state.load() }
    // Each state scrolls by itself, so the one that leaves holds still while the next fades in.
    Subpage(CONTRIBUTORS_TITLE, onBack, scrolls = false) {
        Crossfade(state.content, animationSpec = motionTween(), label = "Contributors") { content ->
            when (content) {
                ContributorsContent.Loading -> Cluster { LoadingBubbles() }
                ContributorsContent.Failed -> LoadFailed(state::load)
                is ContributorsContent.Loaded -> Cluster { ContributorBubbles(content.people, state) { opened = it } }
            }
        }
    }
    val people = (state.content as? ContributorsContent.Loaded)?.people.orEmpty()
    val person = people.firstOrNull { it.login == opened } ?: return
    ContributorSheet(person, state.picture(person), onDismiss = { opened = null })
}

/** The bubbles in the middle of the page while they fit on it, and as a page that scrolls while they don't. */
@Composable
private fun Cluster(bubbles: @Composable () -> Unit) {
    val middle = BiasAlignment(horizontalBias = 0f, verticalBias = PageTokens.CENTER_BIAS)
    Box(Modifier.fillMaxSize().scrollAsPage().pageCardInset(), contentAlignment = middle) { bubbles() }
}

@Composable
private fun LoadFailed(onRetry: () -> Unit) {
    EmptyState(
        "Couldn't load the contributors",
        "Check your connection, or try again later.",
        Res.drawable.symbol_cloud_off,
        "Try again",
        onRetry,
    )
}
