package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.otusfoss.core.avatar.sharedAvatar
import com.otusfoss.core.avatar.ui.presentation.toChipAvatarOr
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar

/** The avatar of an account the other Otus app offers: the [picture] it shares, or else the generated one. */
@Composable
public fun rememberOfferedAvatar(
    picture: ByteArray?,
    name: String,
    email: String,
): ChipAvatar =
    remember(picture, name, email) {
        picture?.let { sharedAvatar(it, name, email) }.toChipAvatarOr(name, email)
    }
