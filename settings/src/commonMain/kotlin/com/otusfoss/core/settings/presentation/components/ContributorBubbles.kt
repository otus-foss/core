package com.otusfoss.core.settings.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalDensity
import com.otusfoss.core.avatar.generatedAvatar
import com.otusfoss.core.designsystem.shared.people.components.AvatarBubble
import com.otusfoss.core.designsystem.shared.people.components.AvatarBubbles
import com.otusfoss.core.designsystem.shared.people.components.bubbleSizes
import com.otusfoss.core.designsystem.theme.tokens.people.AvatarTokens
import com.otusfoss.core.settings.domain.Contributor
import com.otusfoss.core.settings.presentation.ContributorsState

/** The faces of [people], whose pictures [state] fetches. [onOpen] gets the login of a tapped one. */
@Composable
internal fun ContributorBubbles(
    people: List<Contributor>,
    state: ContributorsState,
    onOpen: (login: String) -> Unit,
) {
    val density = LocalDensity.current
    LaunchedEffect(people, state) {
        val sizes = bubbleSizes(people.map { it.contributions })
        people.zip(sizes).forEach { (person, size) ->
            // The sheet shows the same picture, larger than most of the bubbles.
            state.loadPicture(person, with(density) { maxOf(size, AvatarTokens.sheetSize).roundToPx() })
        }
    }
    AvatarBubbles(
        people.map { person ->
            AvatarBubble(
                label = "${person.login}, ${person.contributed}",
                initials = person.initials,
                weight = person.contributions,
                image = state.picture(person),
                onClick = { onOpen(person.login) },
            )
        },
    )
}

/** "740 contributions" or "1 contribution". */
internal val Contributor.contributed: String
    get() = if (contributions == 1) "1 contribution" else "$contributions contributions"

internal val Contributor.initials: String get() = generatedAvatar(login, email = "").initials
