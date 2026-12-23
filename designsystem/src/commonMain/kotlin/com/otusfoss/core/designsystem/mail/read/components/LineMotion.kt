package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.VectorConverter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.otusfoss.core.designsystem.theme.motion.motionTween
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun rememberLineMotion(): LineMotion {
    val scope = rememberCoroutineScope()
    val move = motionTween<Int>()
    val fade = motionTween<Float>()
    return remember(scope, move, fade) { LineMotion(scope, move, fade) }
}

/** How the parts of a line reach a new place, read while measuring. What it shows first is there at once. */
internal class LineMotion(
    private val scope: CoroutineScope,
    private val move: AnimationSpec<Int>,
    private val fade: AnimationSpec<Float>,
) {
    val height = Eased()
    val rowHeight = Eased()
    val titleTop = Eased()
    var detailStart = Eased()
        private set
    private var alpha = Animatable(1f)
    private var under: Boolean? = null

    val detailAlpha: Float get() = alpha.value

    /** A detail that goes under the title, or comes back beside it, fades in there instead of crossing the title. */
    fun settle(words: PlacedWords) {
        if (words.detail == null) return
        val before = under
        under = words.under
        if (before == null || before == words.under) return
        detailStart = Eased()
        alpha = Animatable(0f).also { scope.launch { it.animateTo(1f, fade) } }
    }

    /** A length that moves to each new one. The first is taken at once. */
    inner class Eased {
        private var length: Animatable<Int, AnimationVector1D>? = null

        fun toward(target: Int): Int {
            val moving = length ?: Animatable(target, Int.VectorConverter).also { length = it }
            if (moving.targetValue != target) scope.launch { moving.animateTo(target, move) }
            return moving.value
        }
    }
}
