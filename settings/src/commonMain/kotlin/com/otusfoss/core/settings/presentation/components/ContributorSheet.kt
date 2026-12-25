package com.otusfoss.core.settings.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalUriHandler
import com.otusfoss.core.designsystem.shared.contacts.components.PersonHeading
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.openLink
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.people.elements.ArrivingAvatar
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.people.AvatarTokens
import com.otusfoss.core.settings.domain.Contributor
import com.otusfoss.core.settings.domain.profile

/** Who [person] is on GitHub, with their [picture] once it is here, and the way to their profile. */
@Composable
internal fun ContributorSheet(
    person: Contributor,
    picture: ImageBitmap?,
    onDismiss: () -> Unit,
) {
    val links = LocalUriHandler.current
    val openProfile = UiAction("Open GitHub profile") { openLink(links::openUri, person.profile) }
    SheetFrame(person.login, onDismiss, done = null, showsTitle = false) {
        Column(
            Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(bottom = SheetTokens.inset),
        ) {
            PersonHeading(person.login, person.contributed, listOf(openProfile)) {
                ArrivingAvatar(person.initials, picture, AvatarTokens.sheetSize)
            }
        }
    }
}
