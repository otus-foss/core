package com.otusfoss.core.settings.presentation

import com.otusfoss.core.settings.domain.Contributor
import com.otusfoss.core.settings.domain.ContributorSource
import com.otusfoss.core.settings.presentation.ContributorsContent.Failed
import com.otusfoss.core.settings.presentation.ContributorsContent.Loaded
import com.otusfoss.core.settings.presentation.ContributorsContent.Loading
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ContributorsStateTest {
    private val people = listOf(Contributor("mira-solberg", 12, null), Contributor("tobias", 3, null))

    @Test
    fun nothingIsAskedBeforeThePageOpens() =
        runTest {
            val source = Source { people }
            val state = state(source)
            runCurrent()
            assertEquals(0, source.asked)
            assertEquals(Loading, state.content)
        }

    @Test
    fun openingThePageAgainAsksNothing() =
        runTest {
            val source = Source { people }
            val state = state(source)
            state.load()
            state.load()
            runCurrent()
            assertEquals(Loaded(people), state.content)
            state.load()
            runCurrent()
            assertEquals(1, source.asked)
        }

    @Test
    fun aFailureCanBeTriedAgain() =
        runTest {
            var answer: List<Contributor>? = null
            val source = Source { answer }
            val state = state(source)
            state.load()
            runCurrent()
            assertEquals(Failed, state.content)

            answer = people
            state.load()
            assertEquals(Loading, state.content)
            runCurrent()
            assertEquals(Loaded(people), state.content)
            assertEquals(2, source.asked)
        }

    @Test
    fun nobodyAtAllIsAFailure() =
        runTest {
            val state = state(Source { emptyList() })
            state.load()
            runCurrent()
            assertEquals(Failed, state.content)
        }

    @Test
    fun aPictureIsAskedForOnceAndFourAtATime() =
        runTest {
            val source = Source(picture = { awaitCancellation() }) { people }
            val state = state(source)
            val crowd = List(10) { Contributor("person-$it", 1, null) }
            repeat(2) { crowd.forEach { person -> state.loadPicture(person, size = 96) } }
            runCurrent()
            assertEquals(crowd.take(4).map { it.login }, source.pictures)
        }

    @Test
    fun aMissingPictureLetsTheNextOneLoad() =
        runTest {
            val source = Source { people }
            val state = state(source)
            repeat(2) { people.forEach { person -> state.loadPicture(person, size = 96) } }
            runCurrent()
            assertEquals(people.map { it.login }, source.pictures)
            assertEquals(listOf(null, null), people.map(state::picture))
        }

    private fun TestScope.state(source: ContributorSource) = ContributorsState(source, backgroundScope)

    private class Source(
        private val picture: suspend () -> ByteArray? = { null },
        private val answer: () -> List<Contributor>?,
    ) : ContributorSource {
        var asked = 0
        val pictures = mutableListOf<String>()

        override suspend fun contributors(): List<Contributor>? {
            asked++
            return answer()
        }

        override suspend fun picture(
            contributor: Contributor,
            size: Int,
        ): ByteArray? {
            pictures += contributor.login
            return picture()
        }
    }
}
