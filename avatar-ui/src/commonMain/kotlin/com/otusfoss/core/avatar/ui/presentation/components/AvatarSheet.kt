package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.avatar.AvatarMark
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.avatar.ui.presentation.AvatarDraft
import com.otusfoss.core.avatar.ui.presentation.AvatarKind
import com.otusfoss.core.avatar.ui.presentation.PhotoSource
import com.otusfoss.core.avatar.ui.presentation.isSet
import com.otusfoss.core.designsystem.shared.controls.components.SegmentedToggle
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.components.SheetHeaderAction
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.people.AvatarTokens
import kotlinx.coroutines.launch
import com.otusfoss.core.avatar.ContactAvatar as SavedAvatar

/**
 * Whether the app's website icons are on. While off, the editor offers Website icon only for an
 * avatar that uses it. An app without the switch leaves it true.
 */
public val LocalWebsiteIcons: ProvidableCompositionLocal<Boolean> = compositionLocalOf { true }

/**
 * Edits the avatar of [label], such as one of the user's addresses, all of an account's, or a
 * contact: a big preview, the kinds of avatar, and the choices of the kind picked. A website icon
 * comes from [domain]. Save runs [onSave] with the new avatar; it keeps a saved photo that did not
 * change. Reset, shown once the user has set an avatar, runs [onSave] with null to go back to the
 * generated one. [pickPhoto] is null when the platform cannot pick photos, which hides Your photo.
 */
@Composable
public fun AvatarSheet(
    label: String,
    domain: String,
    shown: ResolvedAvatar?,
    pickPhoto: (suspend () -> SavedAvatar.Photo?)?,
    onSave: (SavedAvatar?) -> Unit,
    onDismiss: () -> Unit,
) {
    AvatarEditorSheet(label, domain, shown, pickPhoto, onSave, onDismiss)
}

/**
 * [AvatarSheet], which [domain] null tells that Website icon takes each address's own site. With
 * [savesShownPhoto], Save also saves a shown photo that did not change.
 */
@Composable
internal fun AvatarEditorSheet(
    label: String,
    domain: String?,
    shown: ResolvedAvatar?,
    pickPhoto: (suspend () -> SavedAvatar.Photo?)?,
    onSave: (SavedAvatar?) -> Unit,
    onDismiss: () -> Unit,
    savesShownPhoto: Boolean = false,
) {
    val canUpload = pickPhoto != null
    val offersWebsite = LocalWebsiteIcons.current || shown?.style?.mark == AvatarMark.Website
    // The sheet follows the avatar as it loads until the user changes something, then keeps their choices.
    val loaded by rememberUpdatedState(
        remember(shown, offersWebsite) { AvatarDraft.of(shown, canUpload, savesShownPhoto, offersWebsite) },
    )
    var edited by remember { mutableStateOf<AvatarDraft?>(null) }
    val draft = edited?.over(loaded) ?: loaded
    var resetting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val pick = {
        scope.launch {
            val photo = pickPhoto?.invoke() ?: return@launch
            edited = (edited ?: loaded).copy(kind = AvatarKind.Photo, source = PhotoSource.Upload, photo = photo)
        }
    }
    SheetFrame(
        "Avatar",
        onDismiss = onDismiss,
        done =
            UiAction("Save", enabled = draft.ready, onClick = {
                val avatar = draft.avatar
                if (resetting) {
                    onSave(null)
                } else if (avatar != null) {
                    onSave(avatar)
                }
                onDismiss()
            }),
        leadingAction =
            if (shown?.isSet == true) {
                { done ->
                    SheetHeaderAction("Reset", {
                        resetting = true
                        done()
                    })
                }
            } else {
                null
            },
    ) {
        Column(
            Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(top = PageTokens.rowGap, bottom = SheetTokens.inset),
        ) {
            AvatarPreview(label, draft, shown, canUpload || offersWebsite) { edited = draft.copy(kind = it) }
            AvatarChoices(
                draft,
                domain,
                onChange = { edited = it },
                onPickPhoto = if (pickPhoto != null) ({ pick() }) else null,
                Modifier.fillMaxWidth(),
                offersWebsite,
            )
        }
    }
}

/** The avatar as [draft] leaves it, over the [label] of whose it is and the kinds to choose from. */
@Composable
private fun AvatarPreview(
    label: String,
    draft: AvatarDraft,
    shown: ResolvedAvatar?,
    hasPhotoSource: Boolean,
    onPickKind: (AvatarKind) -> Unit,
) {
    // Without a picker or Website icon, Photo has only a photo already saved to show.
    val kinds = AvatarKind.entries.filter { it != AvatarKind.Photo || hasPhotoSource || draft.savedPhoto != null }
    Column(
        Modifier.sheetInset().padding(bottom = AvatarTokens.editorGap),
        verticalArrangement = Arrangement.spacedBy(SheetTokens.gap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PersonAvatar(draft.preview(shown), AvatarTokens.editorSize)
        Text(label, color = OtusColors.text2, textAlign = TextAlign.Center)
        SegmentedToggle(kinds.map { it.label }, kinds.indexOf(draft.kind), { onPickKind(kinds[it]) })
    }
}
