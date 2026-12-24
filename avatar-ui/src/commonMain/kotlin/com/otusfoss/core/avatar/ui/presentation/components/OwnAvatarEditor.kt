package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.runtime.Composable
import com.otusfoss.core.avatar.ui.presentation.OwnAccount
import com.otusfoss.core.avatar.ui.presentation.OwnAvatarsState
import com.otusfoss.core.avatar.ui.presentation.everyEdit

/**
 * The editor of the avatar of [email], an address of the only one of [accounts], or of one avatar for
 * every address of them all when it is null. That one asks before it replaces an avatar the user chose.
 */
@Composable
public fun OwnAvatarEditor(
    avatars: OwnAvatarsState,
    accounts: List<OwnAccount>,
    email: String?,
    onDismiss: () -> Unit,
) {
    if (email == null) {
        EveryAvatarSheet(avatars.everyEdit(accounts), onDismiss)
    } else {
        val account = accounts.single()
        AvatarSheet(
            email,
            email.substringAfterLast('@'),
            avatars.avatar(account, email),
            pickPhoto = if (avatars.canPickPhoto) avatars::pickPhoto else null,
            onSave = { avatars.save(account, email, it) },
            onDismiss = onDismiss,
        )
    }
}
