package com.otusfoss.core.designsystem.shared.sidebar.elements

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.InfiniteAnimationPolicy
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.brand_owl_beak
import com.otusfoss.core.designsystem.resources.brand_owl_body
import com.otusfoss.core.designsystem.resources.brand_owl_body_bi
import com.otusfoss.core.designsystem.resources.brand_owl_body_chrome
import com.otusfoss.core.designsystem.resources.brand_owl_body_lesbian
import com.otusfoss.core.designsystem.resources.brand_owl_body_rainbow
import com.otusfoss.core.designsystem.resources.brand_owl_body_trans
import com.otusfoss.core.designsystem.resources.brand_owl_eye_left
import com.otusfoss.core.designsystem.resources.brand_owl_eye_right
import com.otusfoss.core.designsystem.resources.brand_owl_glint_left
import com.otusfoss.core.designsystem.resources.brand_owl_glint_left_chrome
import com.otusfoss.core.designsystem.resources.brand_owl_glint_right
import com.otusfoss.core.designsystem.resources.brand_owl_glint_right_chrome
import com.otusfoss.core.designsystem.resources.brand_owl_happy
import com.otusfoss.core.designsystem.theme.brand.AppIconStyle
import com.otusfoss.core.designsystem.theme.brand.OWL_ART_HEIGHT
import com.otusfoss.core.designsystem.theme.brand.OWL_ART_WIDTH
import com.otusfoss.core.designsystem.theme.brand.OwlArt
import com.otusfoss.core.designsystem.theme.brand.OwlTimeline
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.KeyframeTrack
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * The Otus owl in [style], which glances aside now and then. A tap makes it hop and smile. Its
 * width follows from its height. Any body drawable works with the animated eyes, beak, and smile.
 */
@Composable
internal fun SidebarOwl(
    modifier: Modifier = Modifier,
    style: AppIconStyle = AppIconStyle.Accent,
) {
    val motionScale = LocalMotionScale.current
    val playback = remember { OwlPlayback() }
    var smiles by remember { mutableIntStateOf(0) }
    LaunchedEffect(motionScale, smiles) {
        // With animations off, the owl rests instead of looping without frames.
        if (motionScale.isInfinite()) return@LaunchedEffect
        if (smiles > 0) playback.run(OwlTimeline.Smile, motionScale)

        // Tests and other hosts that stop endless animations can stop the idle loop this way.
        suspend fun idle(): Nothing {
            val system = coroutineContext[MotionDurationScale]
            while (true) {
                // "Remove animations" ends each run at once. Read it outside the flow first: that read writes state.
                if (system?.scaleFactor == 0f) snapshotFlow { system.scaleFactor }.first { it != 0f }
                playback.run(OwlTimeline.Idle, motionScale)
            }
        }
        coroutineContext[InfiniteAnimationPolicy]?.onInfiniteOperation { idle() } ?: idle()
    }
    val look = style.owlLook()
    val detailFilter = look.detailTint?.let(ColorFilter::tint)
    val glintFilter = look.glintTint?.let(ColorFilter::tint)
    Box(
        modifier
            .aspectRatio(OWL_ART_WIDTH / OWL_ART_HEIGHT)
            .semantics { contentDescription = "Otus owl" }
            .clickable(remember { MutableInteractionSource() }, indication = null) { smiles++ }
            // The art faces the other way, as the SVGs mirror it.
            .graphicsLayer { scaleX = -1f },
    ) {
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                rotationZ = playback.value { tilt }
                translationY = playback.value { lift } * size.height / OWL_ART_HEIGHT
                transformOrigin = OwlArt.tiltOrigin
            },
        ) {
            Layer(look.body, colorFilter = look.bodyTint?.let(ColorFilter::tint))
            Layer(Res.drawable.brand_owl_beak, colorFilter = detailFilter)
            Eye(Res.drawable.brand_owl_eye_left, look.leftGlint, OwlArt.leftEye, playback, detailFilter, glintFilter)
            Eye(Res.drawable.brand_owl_eye_right, look.rightGlint, OwlArt.rightEye, playback, detailFilter, glintFilter)
            Layer(
                Res.drawable.brand_owl_happy,
                Modifier.graphicsLayer { alpha = playback.value { happy } },
                colorFilter = detailFilter,
            )
        }
    }
}

/**
 * The owl's body and eye-glint assets for one [AppIconStyle], plus optional tints when the body or
 * facial details follow the theme rather than baked-in art colors.
 */
private class OwlLook(
    val body: DrawableResource,
    val bodyTint: Color? = null,
    val detailTint: Color? = null,
    val leftGlint: DrawableResource = Res.drawable.brand_owl_glint_left,
    val rightGlint: DrawableResource = Res.drawable.brand_owl_glint_right,
    val glintTint: Color? = null,
)

@Composable
private fun AppIconStyle.owlLook(): OwlLook =
    when (this) {
        AppIconStyle.Accent -> accentOwlLook()
        AppIconStyle.Monochrome -> monochromeOwlLook()
        AppIconStyle.Chrome -> chromeOwlLook()
        AppIconStyle.Rainbow -> OwlLook(Res.drawable.brand_owl_body_rainbow)
        AppIconStyle.Trans -> OwlLook(Res.drawable.brand_owl_body_trans)
        AppIconStyle.Bi -> OwlLook(Res.drawable.brand_owl_body_bi)
        AppIconStyle.Lesbian -> OwlLook(Res.drawable.brand_owl_body_lesbian)
    }

@Composable
private fun accentOwlLook(): OwlLook =
    OwlLook(Res.drawable.brand_owl_body, bodyTint = OtusColors.accentRegular, glintTint = OtusColors.accentRegular)

@Composable
private fun monochromeOwlLook(): OwlLook =
    OwlLook(
        Res.drawable.brand_owl_body,
        bodyTint = OtusColors.text1,
        detailTint = OtusColors.bgDark,
        glintTint = OtusColors.text1,
    )

private fun chromeOwlLook(): OwlLook =
    OwlLook(
        Res.drawable.brand_owl_body_chrome,
        leftGlint = Res.drawable.brand_owl_glint_left_chrome,
        rightGlint = Res.drawable.brand_owl_glint_right_chrome,
    )

/** Which run the owl is in, and how far through it. */
@Stable
private class OwlPlayback {
    private var timeline by mutableStateOf(OwlTimeline.Idle)
    private val progress = Animatable(0f)

    /** The current value of one of the timeline's tracks. */
    fun value(track: OwlTimeline.() -> KeyframeTrack): Float = timeline.track().valueAt(progress.value)

    suspend fun run(
        next: OwlTimeline,
        scale: Float,
    ) {
        timeline = next
        progress.snapTo(0f)
        progress.animateTo(1f, TweenSpec(Motion.scaled(next.millis.toFloat(), scale), easing = LinearEasing))
    }
}

/** One eye, which squints around its [center]; its [glint] moves as the owl glances aside. */
@Composable
private fun Eye(
    eye: DrawableResource,
    glint: DrawableResource,
    center: TransformOrigin,
    playback: OwlPlayback,
    eyeFilter: ColorFilter?,
    glintFilter: ColorFilter?,
) = Box(
    Modifier.fillMaxSize().graphicsLayer {
        val open = playback.value { eyes }
        scaleY = open
        alpha = ((open - OwlTimeline.EYES_CLOSED) / (1f - OwlTimeline.EYES_CLOSED)).coerceIn(0f, 1f)
        transformOrigin = center
    },
) {
    Layer(eye, colorFilter = eyeFilter)
    Layer(
        glint,
        colorFilter = glintFilter,
        modifier =
            Modifier.graphicsLayer {
                translationX = playback.value { glanceX } * size.width / OWL_ART_WIDTH
                translationY = playback.value { glanceY } * size.height / OWL_ART_HEIGHT
            },
    )
}

@Composable
private fun Layer(
    image: DrawableResource,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null,
) = Image(
    painterResource(image),
    contentDescription = null,
    modifier = modifier.fillMaxSize(),
    colorFilter = colorFilter,
)
