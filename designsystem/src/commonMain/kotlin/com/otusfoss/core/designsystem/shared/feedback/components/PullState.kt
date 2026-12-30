package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.animation.core.animate
import androidx.compose.foundation.MutatorMutex
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import com.otusfoss.core.designsystem.theme.motion.Motion

/**
 * How far [PullToRefresh] has moved its content, in pixels. The content follows a pull at
 * [FOLLOW] of the finger's distance, and more slowly past [threshold], where a release refreshes.
 */
@Stable
internal class PullState(
    private val threshold: Float,
) {
    private var pulled by mutableFloatStateOf(0f)
    private val moves = MutatorMutex()

    var offset by mutableFloatStateOf(0f)
        private set

    val armed by derivedStateOf { progress >= 1f }

    /** The share of the threshold the content has moved. */
    val progress: Float get() = offset / threshold

    /** Takes [delta] of a drag, and returns how much of it moved the content, from wherever that is now. */
    fun pull(delta: Float): Float {
        val from = if (pulled > 0f) pulled else offset / FOLLOW
        val next = (from + delta).coerceAtLeast(0f)
        val taken = next - from
        if (taken != 0f) {
            pulled = next
            val past = (next * FOLLOW - threshold).coerceAtLeast(0f)
            offset = (next * FOLLOW - past) + threshold * past / (past + threshold)
        }
        return taken
    }

    /** Ends the pull, and returns whether there was one to end. */
    fun release(): Boolean = (pulled > 0f).also { pulled = 0f }

    /** Slides the content to [target]. A newer slide takes over from an older one. */
    suspend fun settle(
        target: Float,
        motionScale: Float,
    ) = moves.mutate {
        animate(offset, target, animationSpec = Motion.tween(scale = motionScale)) { value, _ ->
            if (pulled == 0f) offset = value
        }
    }

    private companion object {
        const val FOLLOW = 0.5f
    }
}
