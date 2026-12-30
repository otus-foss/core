package com.otusfoss.core.scheduling

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/** The same rules on real threads, where tasks start and end at once. */
class CpuSchedulerThreadsTest {
    private data class Load(
        val now: Int = 0,
        val most: Int = 0,
    ) {
        fun plus(change: Int) = Load(now + change, maxOf(most, now + change))
    }

    @Test
    fun limitsHoldUnderManyTasksCancellationsAndNesting() =
        runTest {
            val scheduler = CpuScheduler(processors = 8)
            val all = MutableStateFlow(Load())
            val models = MutableStateFlow(Load())

            fun task(isModel: Boolean) {
                all.update { it.plus(1) }
                if (isModel) models.update { it.plus(1) }
                repeat(2_000) { Random.nextInt() }
                if (isModel) models.update { it.plus(-1) }
                all.update { it.plus(-1) }
            }
            withContext(Dispatchers.Default) {
                withTimeout(30.seconds) {
                    List(2_000) { index ->
                        launch(scheduler.on(WorkPriority.entries[2 + index % 3])) {
                            task(isModel = false)
                            withContext(scheduler.model()) { task(isModel = true) }
                            yield()
                            task(isModel = false)
                        }.also { if (index % 7 == 0) it.cancel() }
                    }.forEach { it.join() }
                }
            }
            assertEquals(0, all.value.now)
            assertTrue(all.value.most <= 3, "${all.value.most} background tasks at once")
            assertTrue(models.value.most <= 2, "${models.value.most} models at once")
        }

    @Test
    fun everyResultArrives() =
        runTest {
            val scheduler = CpuScheduler(processors = 4)
            val results =
                List(1_000) { async(scheduler.on(WorkPriority.entries[it % 5])) { it * 2 } }.awaitAll()
            assertEquals(List(1_000) { it * 2 }, results)
        }
}
