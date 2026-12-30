package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** A gap that closes over time, such as between where something is drawn and where it now belongs. */
@Stable
internal class EasedGap(
    private val scope: CoroutineScope,
) {
    private var closing: Job? = null

    var left by mutableFloatStateOf(0f)
        private set

    fun close(
        gap: Float,
        spec: AnimationSpec<Float>,
    ) {
        closing?.cancel()
        left = gap
        closing = scope.launch { animate(gap, 0f, animationSpec = spec) { value, _ -> left = value } }
    }
}
