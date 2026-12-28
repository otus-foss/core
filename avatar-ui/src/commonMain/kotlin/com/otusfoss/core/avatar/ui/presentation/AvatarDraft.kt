package com.otusfoss.core.avatar.ui.presentation

import com.otusfoss.core.avatar.AvatarColor
import com.otusfoss.core.avatar.AvatarImage
import com.otusfoss.core.avatar.AvatarMark
import com.otusfoss.core.avatar.AvatarOrigin
import com.otusfoss.core.avatar.AvatarStyle
import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.avatar.avatarLetters
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.elements.AvatarSymbols

/** The kinds of avatar the sheet offers, in the order of its toggle. */
internal enum class AvatarKind(
    val label: String,
) {
    Photo("Photo"),
    Icon("Icon"),
    Letters("Letters"),
    ;

    companion object {
        /** What [shown] draws: letters until it loads, since that is what stands in for it. */
        fun of(shown: ResolvedAvatar?): AvatarKind =
            when {
                shown?.style?.mark is AvatarMark.Icon -> Icon
                shown?.image != null -> Photo
                else -> Letters
            }
    }
}

/** Where a Photo avatar comes from. */
internal enum class PhotoSource {
    /** A photo the user picked. */
    Upload,

    /** The website icon of the address's domain. */
    Website,
}

/**
 * The avatar being edited. It keeps every kind's last choice, so switching kinds and back loses
 * nothing. [photo] is a newly picked photo; [savedPhoto] is the one already on the card.
 */
internal data class AvatarDraft(
    val kind: AvatarKind,
    /** An [AvatarColor] id or a custom `#RRGGBB`, as [AvatarStyle.color] stores it. */
    val color: String,
    val letters: String,
    val source: PhotoSource = PhotoSource.Upload,
    val icon: String = AvatarSymbols.icons.keys.first(),
    val photo: ContactAvatar.Photo? = null,
    val savedPhoto: AvatarImage? = null,
) {
    /** False when the kind has nothing to save yet, such as Your photo before a photo is picked. */
    val ready: Boolean
        get() =
            when (kind) {
                AvatarKind.Photo -> source == PhotoSource.Website || photo != null || savedPhoto != null
                AvatarKind.Icon -> true
                AvatarKind.Letters -> letters.isNotEmpty()
            }

    /** What to save, or null when the saved photo stays as it is. */
    val avatar: ContactAvatar?
        get() =
            when (kind) {
                AvatarKind.Photo -> if (source == PhotoSource.Website) styled(AvatarMark.Website) else photo
                AvatarKind.Icon -> styled(AvatarMark.Icon(icon))
                AvatarKind.Letters -> styled(AvatarMark.Letters(letters))
            }

    /**
     * These choices of the user, made while the avatar was still loading, with the photo [loaded] found
     * on the card since.
     */
    fun over(loaded: AvatarDraft): AvatarDraft = copy(savedPhoto = loaded.savedPhoto, photo = photo ?: loaded.photo)

    /**
     * The preview. Website icon shows the icon when [shown] already came from it, and the initials
     * on the color otherwise, since the lookup runs only after saving.
     */
    fun preview(shown: ResolvedAvatar?): ChipAvatar {
        val initials = shown?.fallback?.initials.orEmpty()
        return when {
            kind != AvatarKind.Photo -> (avatar as ContactAvatar.Styled).style.toChipAvatar()
            source == PhotoSource.Website -> websitePreview(shown, initials)
            else -> ChipAvatar(initials, shown?.fallback?.colorIndex ?: 0, (photo?.image ?: savedPhoto)?.bytes)
        }
    }

    private fun websitePreview(
        shown: ResolvedAvatar?,
        initials: String,
    ): ChipAvatar =
        shown
            ?.takeIf { it.origin == AvatarOrigin.Domain }
            ?.image
            ?.let { ChipAvatar(initials, colorIndex = 0, it.bytes) }
            ?: styledChip(initials, color)

    private fun styled(mark: AvatarMark) = ContactAvatar.Styled(AvatarStyle(color, mark))

    companion object {
        /**
         * Starts from what [shown] draws now. An avatar the user never set starts on Your photo, or
         * on Website icon when [canUpload] is false, or on Letters when [offersWebsite] is false too.
         * With [savesShownPhoto], a photo already shown is saved too, for a save that writes it to
         * cards that lack it.
         */
        fun of(
            shown: ResolvedAvatar?,
            canUpload: Boolean,
            savesShownPhoto: Boolean = false,
            offersWebsite: Boolean = true,
        ): AvatarDraft {
            val fallback = shown?.fallback
            val color = AvatarColor.entries[(fallback?.colorIndex ?: 0) % AvatarColor.entries.size].id
            val source = if (canUpload || !offersWebsite) PhotoSource.Upload else PhotoSource.Website
            val kind = if (canUpload || offersWebsite) AvatarKind.Photo else AvatarKind.Letters
            val initial = AvatarDraft(kind, color, avatarLetters(fallback?.initials.orEmpty()), source)
            val style = shown?.style
            val savedPhoto = shown?.takeIf { it.origin == AvatarOrigin.Contact }?.image
            return when {
                style != null -> {
                    initial.with(style)
                }

                savedPhoto != null -> {
                    initial.copy(
                        kind = AvatarKind.Photo,
                        source = PhotoSource.Upload,
                        photo = savedPhoto.takeIf { savesShownPhoto }?.asPhoto(),
                        savedPhoto = savedPhoto,
                    )
                }

                else -> {
                    initial
                }
            }
        }

        private fun AvatarDraft.with(style: AvatarStyle): AvatarDraft {
            val styled = copy(color = style.color)
            return when (val mark = style.mark) {
                AvatarMark.Website -> styled.copy(source = PhotoSource.Website)
                is AvatarMark.Letters -> styled.copy(kind = AvatarKind.Letters, letters = mark.text)
                is AvatarMark.Icon -> styled.copy(kind = AvatarKind.Icon, icon = mark.name)
            }
        }
    }
}

/** This image to save again, or null when a card could not give it back. */
private fun AvatarImage.asPhoto(): ContactAvatar.Photo? {
    fun has(
        at: Int,
        signature: String,
    ) = signature.indices.all { bytes.getOrNull(at + it) == signature[it].code.toByte() }
    val type =
        when {
            has(0, "\u0089PNG") -> "image/png"
            has(0, "\u00FF\u00D8\u00FF") -> "image/jpeg"
            has(0, "RIFF") && has(at = 8, "WEBP") -> "image/webp"
            else -> null
        }
    return type?.let { ContactAvatar.Photo(this, it) }
}
