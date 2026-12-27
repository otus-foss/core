package com.otusfoss.core.settings.data

import com.otusfoss.core.avatar.AvatarImageLoader
import com.otusfoss.core.avatar.HttpAvatarImageLoader
import com.otusfoss.core.settings.domain.Contributor
import com.otusfoss.core.settings.domain.ContributorSource
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLBuilder
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * Reads who contributed to the public [repositories] of Otus from GitHub, without a token, and adds up
 * each person's contributions. Bots are left out. One repository that can't be read fails the whole
 * answer, since the sums would be wrong without it. It asks GitHub and its avatar host only, following no
 * redirect elsewhere, and sends nothing for as long as GitHub asked it to wait.
 */
public class GitHubContributors(
    private val http: HttpClient = HttpClient(),
    private val pictures: AvatarImageLoader = HttpAvatarImageLoader(onlyHost = PICTURE_HOST),
    private val repositories: List<String> = OTUS_REPOSITORIES,
) : ContributorSource {
    private val api = http.config { followRedirects = false }
    private var waitUntil: TimeMark? = null

    override suspend fun contributors(): List<Contributor>? {
        if (waitUntil?.hasNotPassedNow() == true) return null
        return runCatching { coroutineScope { repositories.map { async { answers(it) } }.awaitAll() } }
            .getOrElse { if (it is CancellationException) throw it else null }
            ?.flatten()
            ?.filter { it.type != BOT && it.contributions > 0 && LOGIN.matches(it.login) }
            ?.groupBy { it.login }
            ?.map { (login, answers) -> contributor(login, answers) }
            ?.sortedWith(compareByDescending(Contributor::contributions).thenBy { it.login.lowercase() })
    }

    override suspend fun picture(
        contributor: Contributor,
        size: Int,
    ): ByteArray? {
        val address = contributor.picture?.takeIf(::isGitHubPicture) ?: return null
        return pictures.load(sized(address, size))?.bytes
    }

    /** Every contributor of [repository], page after page until one is not full. */
    private suspend fun answers(repository: String): List<Answer> {
        val all = mutableListOf<Answer>()
        for (page in 1..MAX_PAGES) {
            val answers = page(repository, page)
            all += answers
            if (answers.size < PAGE_SIZE) break
        }
        // A ranking that changes between two requests lists someone on both pages.
        return all.distinctBy { it.login }
    }

    private suspend fun page(
        repository: String,
        page: Int,
    ): List<Answer> {
        val response =
            api.get("https://api.github.com/repos/$repository/contributors?per_page=$PAGE_SIZE&page=$page") {
                header("Accept", "application/vnd.github+json")
            }
        // GitHub answers so, without a body, for a repository that has no commits yet.
        if (response.status == HttpStatusCode.NoContent) return emptyList()
        val wait = response.headers[HttpHeaders.RetryAfter]?.toLongOrNull()
        if (!response.status.isSuccess() && wait != null) waitUntil = TimeSource.Monotonic.markNow() + wait.seconds
        check(response.status.isSuccess()) { "GitHub contributors answered ${response.status}" }
        return json.decodeFromString(response.bodyAsText())
    }

    @Serializable
    private class Answer(
        /** Missing for someone without an account, whom GitHub lists only when asked to. */
        val login: String = "",
        val type: String = "",
        val contributions: Int = 0,
        @SerialName("avatar_url") val picture: String? = null,
    )

    private companion object {
        val OTUS_REPOSITORIES = listOf("mail", "calendar", "core", "relay-server").map { "otus-foss/$it" }
        const val BOT = "Bot"
        const val PAGE_SIZE = 100

        /** GitHub names at most 500 people of a repository; an answer that goes on past them has no end. */
        const val MAX_PAGES = 5

        /** What GitHub allows: up to 39 letters, digits, and single hyphens, with no hyphen at either end. */
        val LOGIN = Regex("(?=.{1,39}$)[A-Za-z0-9]+(-[A-Za-z0-9]+)*")
        val json = Json { ignoreUnknownKeys = true }

        fun contributor(
            login: String,
            answers: List<Answer>,
        ) = Contributor(
            login,
            answers.sumOf { it.contributions.toLong() }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
            answers.firstNotNullOfOrNull { answer -> answer.picture?.takeIf(::isGitHubPicture) },
        )
    }
}

/** Whether [address] is a `https` address on the host of GitHub's avatars, which an answer could otherwise pick. */
internal fun isGitHubPicture(address: String): Boolean {
    val url = runCatching { Url(address) }.getOrNull() ?: return false
    return url.protocol == URLProtocol.HTTPS && url.host == PICTURE_HOST && url.port == URLProtocol.HTTPS.defaultPort
}

/** [address] with the picture [size] pixels wide. */
private fun sized(
    address: String,
    size: Int,
): String = URLBuilder(address).apply { parameters["s"] = size.toString() }.buildString()

private const val PICTURE_HOST = "avatars.githubusercontent.com"
