package com.otusfoss.core.settings.data

import com.otusfoss.core.avatar.AvatarImage
import com.otusfoss.core.settings.domain.Contributor
import com.otusfoss.core.settings.domain.profile
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GitHubContributorsTest {
    private val asked = mutableListOf<Url>()
    private val pictures = mutableListOf<String>()

    @Test
    fun everyPersonsContributionsToAllRepositoriesAddUpMostFirst() =
        runTest {
            val source =
                source(
                    "one" to listOf(answer("mira-solberg", 7), answer("Tobias", 3), answer("anna", 5)),
                    "two" to listOf(answer("Tobias", 6), answer("anna", 2), answer("Bela", 7)),
                )
            assertEquals(
                listOf("Tobias" to 9, "anna" to 7, "Bela" to 7, "mira-solberg" to 7),
                source.contributors()?.map { it.login to it.contributions },
            )
        }

    @Test
    fun itAsksForEachPageUntilOneIsNotFull() =
        runTest {
            val everyone = List(230) { answer("person-$it", contributions = 230 - it) }
            assertEquals(230, source("one" to everyone).contributors()?.size)
            assertEquals(listOf("1", "2", "3"), asked.map { it.parameters["page"] })
            assertEquals(setOf("100"), asked.map { it.parameters["per_page"] }.toSet())
            assertEquals("https://api.github.com/repos/one/contributors", asked.first().toString().substringBefore('?'))
        }

    @Test
    fun anAnswerThatNeverEndsStops() =
        runTest {
            val page = List(100) { answer("person-$it", contributions = 1) }.joinToString(",", "[", "]")
            contributors(MockEngine { respond(page) }, "one").contributors()
            val engine = MockEngine { respond(page) }
            contributors(engine, "one").contributors()
            assertEquals(5, engine.requestHistory.size)
        }

    @Test
    fun byDefaultItAsksForOtussFourRepositories() =
        runTest {
            val engine = MockEngine { respond("[]") }
            GitHubContributors(HttpClient(engine), { null }).contributors()
            assertEquals(
                setOf("mail", "calendar", "core", "relay-server").map { "/repos/otus-foss/$it/contributors" }.toSet(),
                engine.requestHistory.map { it.url.encodedPath }.toSet(),
            )
        }

    @Test
    fun botsAndNamesGitHubWouldNotAllowAreLeftOut() =
        runTest {
            val refused =
                listOf(
                    "",
                    "-anna",
                    "anna-",
                    "an--na",
                    "anna/../evil",
                    "anna?tab=x",
                    "anna#x",
                    "a b",
                    "änna",
                    "a".repeat(40),
                )
            val people =
                refused.map { answer(it, 5) } + answer("dependabot", 9, type = "Bot") + answer("a".repeat(39), 1)
            assertEquals(listOf("a".repeat(39)), source("one" to people).contributors()?.map { it.login })
        }

    @Test
    fun someoneWithoutContributionsOrAnAccountIsLeftOut() =
        runTest {
            val anonymous = """{"type": "Anonymous", "name": "Anna", "contributions": 4}"""
            val people = listOf(answer("anna", 0), answer("bela", -3), anonymous, answer("cleo", 1))
            assertEquals(listOf("cleo"), source("one" to people).contributors()?.map { it.login })
        }

    @Test
    fun aPictureFromAnywhereElseIsNoPicture() =
        runTest {
            listOf(
                "http://avatars.githubusercontent.com/u/1",
                "https://avatars.githubusercontent.com.evil.example/u/1",
                "https://avatars.githubusercontent.com@evil.example/u/1",
                "https://avatars.githubusercontent.com:8443/u/1",
                "https://evil.example/u/1",
                "file:///u/1",
                "nonsense",
            ).forEach { address ->
                val person = source("one" to listOf(answer("anna", 1, address))).contributors()?.single()
                assertEquals(Contributor("anna", 1, picture = null), person, address)
                assertNull(source().picture(Contributor("anna", 1, address), size = 96), address)
            }
            assertEquals(emptyList(), pictures)
        }

    @Test
    fun aPictureIsAskedForInTheSizeItNeeds() =
        runTest {
            val anna = Contributor("anna", 1, "$PICTURES/u/1?v=4")
            assertContentEquals(byteArrayOf(1), source().picture(anna, size = 96))
            source().picture(anna.copy(picture = "$PICTURES/u/1?s=20"), size = 96)
            assertEquals(listOf("$PICTURES/u/1?v=4&s=96", "$PICTURES/u/1?s=96"), pictures)
            assertNull(source().picture(anna.copy(picture = null), size = 96))
        }

    @Test
    fun aProfileIsAPageOnGitHub() =
        assertEquals("https://github.com/mira-solberg", Contributor("mira-solberg", 1, null).profile)

    @Test
    fun oneRepositoryThatFailsFailsTheAnswer() =
        runTest {
            for (status in listOf(
                HttpStatusCode.NotFound,
                HttpStatusCode.Forbidden,
                HttpStatusCode.InternalServerError,
            )) {
                val engine =
                    MockEngine {
                        if ("two" in
                            it.url.encodedPath
                        ) {
                            respond("{}", status)
                        } else {
                            respond("[${answer("anna", 1)}]")
                        }
                    }
                assertNull(contributors(engine, "one", "two").contributors(), "$status")
            }
            assertNull(contributors(MockEngine { respond("{}") }, "one").contributors(), "no list")
            assertNull(contributors(MockEngine { error("offline") }, "one").contributors(), "offline")
        }

    @Test
    fun aRepositoryWithoutCommitsHasNobody() =
        runTest {
            val engine =
                MockEngine {
                    if ("two" in
                        it.url.encodedPath
                    ) {
                        respond("", HttpStatusCode.NoContent)
                    } else {
                        respond("[${answer("anna", 1)}]")
                    }
                }
            assertEquals(1, contributors(engine, "one", "two").contributors()?.size)
        }

    @Test
    fun someoneListedOnTwoPagesIsCountedOnce() =
        runTest {
            val people = List(100) { answer("person-$it", contributions = 2) } + answer("person-99", 2)
            val found = source("one" to people).contributors()
            assertEquals(2, found?.single { it.login == "person-99" }?.contributions)
        }

    @Test
    fun noRedirectIsFollowed() =
        runTest {
            val elsewhere = headersOf(HttpHeaders.Location, "https://elsewhere.org/list")
            val engine = MockEngine { respond("", HttpStatusCode.MovedPermanently, elsewhere) }
            assertNull(contributors(engine, "one").contributors())
            assertEquals(1, engine.requestHistory.size)
        }

    @Test
    fun nothingIsSentWhileGitHubAsksToWait() =
        runTest {
            val wait = headersOf(HttpHeaders.RetryAfter, "90")
            val engine = MockEngine { respond("", HttpStatusCode.TooManyRequests, wait) }
            val source = contributors(engine, "one")
            assertNull(source.contributors())
            assertNull(source.contributors())
            assertEquals(1, engine.requestHistory.size)
        }

    /** Answers each repository's people in pages, as GitHub does. */
    private fun source(vararg repositories: Pair<String, List<String>>): GitHubContributors {
        val people = repositories.toMap()
        val engine =
            MockEngine { request ->
                asked += request.url
                val repository =
                    request.url.encodedPath
                        .removePrefix("/repos/")
                        .removeSuffix("/contributors")
                val page = checkNotNull(request.url.parameters["page"]).toInt()
                respond(
                    people
                        .getValue(repository)
                        .drop((page - 1) * 100)
                        .take(100)
                        .joinToString(",", "[", "]"),
                )
            }
        return contributors(engine, *people.keys.toTypedArray())
    }

    private fun contributors(
        engine: MockEngine,
        vararg repositories: String,
    ) = GitHubContributors(
        HttpClient(engine),
        {
            pictures += it
            AvatarImage(byteArrayOf(1))
        },
        repositories.toList(),
    )

    private fun answer(
        login: String,
        contributions: Int,
        picture: String = "$PICTURES/u/1?v=4",
        type: String = "User",
    ) = """{"login": "$login", "type": "$type", "contributions": $contributions, "avatar_url": "$picture", "id": 1}"""

    private companion object {
        const val PICTURES = "https://avatars.githubusercontent.com"
    }
}
