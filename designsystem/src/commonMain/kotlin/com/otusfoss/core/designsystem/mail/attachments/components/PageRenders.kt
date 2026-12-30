package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/** A sharp bitmap of [part] of a page, drawn over its page bitmap. */
internal class PartBitmap(
    val part: Rect,
    val image: ImageBitmap,
)

/** How long a view holds still before it is worth drawing sharp. A newer view cancels the wait. */
private const val SETTLE_MILLIS = 120L

/**
 * The bitmaps drawn so far. An older one stays until its replacement is ready, so nothing blinks, and
 * what was asked for is kept apart from what is shown, so an answer of null is not asked for again.
 */
@Stable
internal class PageRenders(
    private val pages: ZoomPages,
) {
    val bases = mutableStateMapOf<Int, ImageBitmap>()
    val parts = mutableStateMapOf<Int, PartBitmap>()
    private val askedBases = mutableStateMapOf<Int, RenderRequest>()
    private val askedParts = mutableStateMapOf<Int, RenderRequest>()

    fun next(plan: RenderPlan): RenderRequest? = plan.requests.firstOrNull { asked(it)[it.index] != it }

    /** Drops what is far away, and every part once no page needs one. */
    fun keep(plan: RenderPlan) {
        listOf(bases, parts, askedBases, askedParts).forEach { held -> held.keys.retain { it in plan.near } }
        if (plan.requests.any { it.part != null }) return
        parts.clear()
        askedParts.clear()
    }

    suspend fun draw(request: RenderRequest) {
        if (request.part != null) delay(SETTLE_MILLIS)
        val image = pages.render(request.index, request.size, request.part)
        if (image != null) store(request, image)
        asked(request)[request.index] = request
    }

    private fun store(
        request: RenderRequest,
        image: ImageBitmap,
    ) {
        val part = request.part
        if (part == null) bases[request.index] = image else parts[request.index] = PartBitmap(part, image)
    }

    private fun asked(request: RenderRequest) = if (request.part == null) askedBases else askedParts
}

private fun <K> MutableSet<K>.retain(keep: (K) -> Boolean) {
    filterNot(keep).forEach { remove(it) }
}

/** Draws what [state] shows, one bitmap after another, and cancels one that the view has moved past. */
@Composable
internal fun rememberPageRenders(
    pages: ZoomPages,
    state: ZoomState,
): PageRenders {
    val renders = remember(pages) { PageRenders(pages) }
    LaunchedEffect(renders, state) {
        val plan = derivedStateOf { state.layout?.renderPlan(state.camera) }
        launch { snapshotFlow { plan.value }.filterNotNull().collect(renders::keep) }
        snapshotFlow { plan.value?.let(renders::next) }
            .collectLatest { request -> request?.let { renders.draw(it) } }
    }
    return renders
}
