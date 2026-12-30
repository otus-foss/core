package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.ZoomTokens

/** One page: a quiet tone until its bitmap fades in, with the sharp part over it when zoomed in. */
@Composable
internal fun ZoomPage(
    index: Int,
    description: String,
    renders: PageRenders,
    state: ZoomState,
    zooms: List<CustomAccessibilityAction>,
    modifier: Modifier = Modifier,
) {
    val drawn by remember(renders) { derivedStateOf { index in renders.bases } }
    // A page that was drawn before it scrolled back in is content that is there, so it does not fade.
    val shown = remember(renders) { Animatable(Snapshot.withoutReadObservation { if (drawn) 1f else 0f }) }
    val fade = motionTween<Float>()
    LaunchedEffect(drawn) { if (drawn) shown.animateTo(1f, fade) }
    Box(
        modifier
            .semantics {
                contentDescription = description
                role = Role.Image
                customActions = zooms
            }.drawBehind {
                drawRect(OtusColors.bgLight)
                renders.bases[index]?.let { drawPicture(it, alpha = shown.value) }
                renders.parts[index]?.let { drawPart(it) }
                if (OtusColors.palette.isLight) drawEdge(state.camera.scale)
            },
    )
}

/** Stretches [image] over the whole drawing area. */
private fun DrawScope.drawPicture(
    image: ImageBitmap,
    alpha: Float = 1f,
) = scale(size.width / image.width, size.height / image.height, pivot = Offset.Zero) {
    drawImage(image, alpha = alpha)
}

private fun DrawScope.drawPart(picture: PartBitmap) {
    val (part, image) = picture.part to picture.image
    translate(part.left * size.width, part.top * size.height) {
        scale(part.width * size.width / image.width, part.height * size.height / image.height, pivot = Offset.Zero) {
            drawImage(image)
        }
    }
}

/** Keeps a white page apart from a white screen, one screen pixel width at any zoom. */
private fun DrawScope.drawEdge(zoom: Float) =
    drawRect(OtusColors.strokeBgDark, style = Stroke(ZoomTokens.pageEdge.toPx() / zoom))
