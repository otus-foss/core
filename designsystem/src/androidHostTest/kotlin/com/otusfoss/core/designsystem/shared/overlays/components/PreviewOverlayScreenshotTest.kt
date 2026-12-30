package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.mail.inbox.components.MailPreviewHeader
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_archive
import com.otusfoss.core.designsystem.resources.symbol_delete
import com.otusfoss.core.designsystem.resources.symbol_reply
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class PreviewOverlayScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun short() = compose.screenScreenshot("preview_overlay") { Page() }

    @Test
    fun shortLight() =
        compose.screenScreenshot(
            "preview_overlay_light",
            palette = ThemeChoice(ThemeBase.Light).palette,
        ) { Page() }

    @Test
    fun shortBlack() =
        compose.screenScreenshot(
            "preview_overlay_black",
            palette = ThemeChoice(ThemeBase.Black).palette,
        ) { Page() }

    @Test
    fun heldRow() = compose.screenScreenshot("preview_overlay_held_row") { Page(body = null) }

    @Test
    fun longContentScrollsUnderAFade() =
        compose.screenScreenshot("preview_overlay_long") { Page(SUBJECT.repeat(4), BODY.repeat(12)) }

    @Test
    @Config(qualifiers = "w720dp-h360dp-land-xhdpi")
    fun menuSitsBesideTheCardOnAShortWideScreen() =
        compose.screenScreenshot("preview_overlay_wide") { Page(body = BODY.repeat(6)) }

    @Composable
    private fun Page(
        subject: String = SUBJECT,
        body: String? = BODY,
    ) {
        Box(Modifier.fillMaxSize().background(OtusColors.bgRegular))
        PreviewOverlay(
            Unit,
            origin = { Rect(16f, 300f, 704f, 432f) },
            PreviewCard(
                "Preview",
                header = {
                    MailPreviewHeader(subject, "Grace Hopper", "Yesterday") {
                        Box(Modifier.size(EntryTokens.avatarSize).background(OtusColors.accentDark, CircleShape))
                    }
                },
                lifts = body == null,
                body = { if (body != null) Text(body, Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) },
            ),
            actions = {
                listOf(
                    UiAction("Reply", Res.drawable.symbol_reply) {},
                    UiAction("Archive", Res.drawable.symbol_archive) {},
                    UiAction("Delete", Res.drawable.symbol_delete) {},
                )
            },
            onOpen = {},
            onDismiss = {},
        )
    }

    private companion object {
        const val SUBJECT = "Notes from Thursday "
        const val BODY = "The compiler notes are done, and I would like a second pair of eyes on them. "
    }
}
