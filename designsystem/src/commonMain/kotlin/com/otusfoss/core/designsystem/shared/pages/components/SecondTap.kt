package com.otusfoss.core.designsystem.shared.pages.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * Keeps the second tap of a double tap from pressing what came under the finger when the first one
 * changed the [page], such as Save where New event was. Touches count again after the time a page
 * slide takes at regular speed, whatever speed the user chose.
 */
@Composable
public fun Modifier.ignoreSecondTap(page: Any): Modifier {
    var settled by remember { mutableStateOf(page) }
    LaunchedEffect(page) {
        if (settled != page) delay(Motion.millis(MotionSpeed.Normal).milliseconds)
        settled = page
    }
    return ignoreTouches(settled != page)
}

/**
 * Keeps touches from everything inside while [ignored], so a surface that is on its way out after
 * one action, such as Save, cannot take a second one, such as Delete.
 */
internal fun Modifier.ignoreTouches(ignored: Boolean): Modifier =
    if (!ignored) {
        this
    } else {
        pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }
    }
