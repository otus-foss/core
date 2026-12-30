package com.otusfoss.core.settings.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import com.otusfoss.core.designsystem.shared.people.elements.decodeImage
import com.otusfoss.core.settings.domain.Contributor
import com.otusfoss.core.settings.domain.ContributorSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

/** What the Contributors page shows. */
internal sealed interface ContributorsContent {
    data object Loading : ContributorsContent

    data object Failed : ContributorsContent

    data class Loaded(
        val people: List<Contributor>,
    ) : ContributorsContent
}

/**
 * The people who contributed to Otus and their pictures. Nothing is asked before the page opens, and
 * what arrived stays for as long as this state lives, so keep one per process, with a [scope] as long.
 */
public class ContributorsState(
    private val source: ContributorSource,
    private val scope: CoroutineScope,
    private val decoding: CoroutineContext = Dispatchers.Default,
) {
    internal var content: ContributorsContent by mutableStateOf(ContributorsContent.Loading)
        private set

    private var loading = false
    private val pictures = mutableStateMapOf<String, ImageBitmap>()
    private val asked = mutableSetOf<String>()
    private val downloads = Semaphore(MAX_DOWNLOADS)

    internal fun picture(contributor: Contributor): ImageBitmap? = pictures[contributor.login]

    /** Asks for the people, unless they are here or on their way. */
    internal fun load() {
        if (loading || content is ContributorsContent.Loaded) return
        loading = true
        content = ContributorsContent.Loading
        scope.launch {
            val people = source.contributors()
            content = if (people.isNullOrEmpty()) ContributorsContent.Failed else ContributorsContent.Loaded(people)
            loading = false
        }
    }

    /** Asks once for the picture of [contributor], [size] pixels wide. Without one, their initials stay. */
    internal fun loadPicture(
        contributor: Contributor,
        size: Int,
    ) {
        if (!asked.add(contributor.login)) return
        scope.launch {
            // Each download has a time limit, which must not run out while others go first.
            val bytes = downloads.withPermit { source.picture(contributor, size) } ?: return@launch
            val image = withContext(decoding) { decodeImage(bytes, size) } ?: return@launch
            pictures[contributor.login] = image
        }
    }

    private companion object {
        const val MAX_DOWNLOADS = 4
    }
}
