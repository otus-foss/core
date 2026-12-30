package com.otusfoss.core.scheduling

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** What starts, and in which order, on threads the test holds. */
class CpuSchedulerTest {
    private val threads = HeldThreads()
    private val done = mutableListOf<String>()
    private val scope = CoroutineScope(Job())

    private fun scheduler(processors: Int) = CpuScheduler(processors, threads)

    private fun launchOn(
        place: CoroutineDispatcher,
        name: String = "",
    ): Job = scope.launch(place) { done += name }

    private fun CpuScheduler.fill(
        priority: WorkPriority,
        count: Int = 20,
    ) = repeat(count) { launchOn(on(priority), priority.name) }

    @Test
    fun backgroundWorkSharesOneLimitOnEachDevice() {
        mapOf(4 to 1, 6 to 2, 8 to 3, 12 to 4).forEach { (processors, limit) ->
            val held = HeldThreads()
            val scheduler = CpuScheduler(processors, held)
            listOf(WorkPriority.Normal, WorkPriority.Low, WorkPriority.Idle).forEach { priority ->
                repeat(5) { launchOn(scheduler.on(priority)) }
            }
            assertEquals(limit, held.running, "$processors processors")
            held.endFirst()
            assertEquals(limit, held.running, "$processors processors, one ended")
        }
    }

    @Test
    fun modelsCountAgainstBothLimits() {
        mapOf(4 to 1, 6 to 1, 8 to 2, 12 to 2).forEach { (processors, limit) ->
            val held = HeldThreads()
            val scheduler = CpuScheduler(processors, held)
            repeat(5) { launchOn(scheduler.model()) }
            assertEquals(limit, held.running, "$processors processors")
            repeat(5) { launchOn(scheduler.on(WorkPriority.Low)) }
            assertEquals(CpuLimits.of(processors).background, held.running, "$processors processors with other work")
        }
    }

    @Test
    fun aModelForTheScreenGoesFirstWithinTheSameLimits() {
        mapOf(4 to 1, 6 to 1, 8 to 2, 12 to 2).forEach { (processors, limit) ->
            val held = HeldThreads()
            val scheduler = CpuScheduler(processors, held)
            repeat(5) { launchOn(scheduler.model(WorkPriority.High)) }
            repeat(5) { launchOn(scheduler.model(WorkPriority.Immediate)) }
            assertEquals(limit, held.running, "$processors processors")
        }
        val scheduler = scheduler(processors = 4)
        launchOn(scheduler.model(), "running")
        launchOn(scheduler.model(), "ahead")
        launchOn(scheduler.on(WorkPriority.Normal), "sync")
        launchOn(scheduler.model(WorkPriority.High), "on screen")
        threads.endAll()
        assertEquals(listOf("running", "on screen", "sync", "ahead"), done)
    }

    @Test
    fun easedModelsKeepToOnePlaceInTheirOrder() {
        val scheduler = scheduler(processors = 12)
        scope.launch(Dispatchers.Unconfined) { scheduler.eased { awaitCancellation() } }
        launchOn(scheduler.model(), "running")
        launchOn(scheduler.model(), "ahead")
        launchOn(scheduler.model(WorkPriority.High), "on screen")
        assertEquals(1, threads.running)
        threads.endFirst()
        assertEquals(1, threads.running)
        threads.endAll()
        assertEquals(listOf("running", "on screen", "ahead"), done)
    }

    @Test
    fun modelsOfAnyPriorityLeaveTheScreenItsThreads() {
        listOf(2 to 1, 4 to 2, 8 to 5).forEach { (processors, high) ->
            val held = HeldThreads()
            val scheduler = CpuScheduler(processors, held)
            WorkPriority.entries.forEach { priority -> repeat(5) { launchOn(scheduler.model(priority)) } }
            val models = held.running
            repeat(20) { launchOn(scheduler.on(WorkPriority.High)) }
            assertEquals(models + high, held.running, "$processors processors")
            launchOn(scheduler.on(WorkPriority.Immediate))
            assertEquals(models + high + 1, held.running, "$processors processors, immediate")
        }
    }

    @Test
    fun aModelWithoutAPlaceDoesNotHoldUpWhatFollows() {
        val scheduler = scheduler(processors = 6)
        launchOn(scheduler.model(), "first model")
        launchOn(scheduler.model(), "second model")
        launchOn(scheduler.on(WorkPriority.Idle), "upkeep")
        threads.endFirst()
        threads.endFirst()
        assertEquals(listOf("first model", "upkeep"), done)
    }

    @Test
    fun workOnScreenStartsWhileTheBackgroundIsFull() {
        listOf(1, 2, 4, 8).forEach { processors ->
            val held = HeldThreads()
            val scheduler = CpuScheduler(processors, held)
            repeat(20) { launchOn(scheduler.on(WorkPriority.Normal)) }
            val before = held.running
            launchOn(scheduler.on(WorkPriority.High))
            assertEquals(before + 1, held.running, "$processors processors, high")
            launchOn(scheduler.on(WorkPriority.Immediate))
            assertEquals(before + 2, held.running, "$processors processors, immediate")
        }
    }

    @Test
    fun highWorkLeavesAThreadForWhatTheUserOpens() {
        val scheduler = scheduler(processors = 8)
        scheduler.fill(WorkPriority.High)
        assertEquals(7, threads.running)
        launchOn(scheduler.on(WorkPriority.Immediate))
        assertEquals(8, threads.running)
    }

    @Test
    fun highWorkMakesRoomForTheBackgroundThatRuns() {
        val scheduler = scheduler(processors = 8)
        scheduler.fill(WorkPriority.Normal)
        scheduler.fill(WorkPriority.High)
        assertEquals(7, threads.running)
    }

    @Test
    fun moreUrgentWorkGoesFirst() {
        val scheduler = scheduler(processors = 4)
        launchOn(scheduler.on(WorkPriority.Idle), "running")
        listOf(WorkPriority.Idle, WorkPriority.Low, WorkPriority.Normal).forEach { scheduler.fill(it, count = 1) }
        threads.endAll()
        assertEquals(listOf("running", "Normal", "Low", "Idle"), done)
    }

    @Test
    fun workOfOnePriorityKeepsItsOrder() {
        val scheduler = scheduler(processors = 4)
        repeat(6) { launchOn(scheduler.on(WorkPriority.Low), "$it") }
        threads.endAll()
        assertEquals(List(6) { "$it" }, done)
    }

    @Test
    fun aLongSyncDoesNotStarveTheRest() {
        val scheduler = scheduler(processors = 4)
        scheduler.fill(WorkPriority.Normal, count = 100)
        launchOn(scheduler.on(WorkPriority.Low), "low")
        launchOn(scheduler.on(WorkPriority.Idle), "idle")
        threads.endAll()
        assertTrue(done.indexOf("low") in 8..10, "low ran at ${done.indexOf("low")}")
        assertTrue(done.indexOf("idle") in 8..11, "idle ran at ${done.indexOf("idle")}")
    }

    @Test
    fun workThatWasCancelledInTheLineNeverRuns() {
        val scheduler = scheduler(processors = 4)
        launchOn(scheduler.on(WorkPriority.Low), "running")
        launchOn(scheduler.on(WorkPriority.Low), "stale").cancel()
        launchOn(scheduler.on(WorkPriority.Low), "next")
        threads.endAll()
        assertEquals(listOf("running", "next"), done)
    }

    @Test
    fun failedAndCancelledWorkGivesItsPlaceBack() {
        val scheduler = scheduler(processors = 4)
        val failing = CoroutineScope(Job() + CoroutineExceptionHandler { _, _ -> })
        failing.launch(scheduler.on(WorkPriority.Low)) { error("broken") }
        scope.launch(scheduler.on(WorkPriority.Low)) { awaitCancellation() }.also {
            threads.endFirst()
            threads.endFirst()
            it.cancel()
        }
        threads.endAll()
        scheduler.fill(WorkPriority.Low)
        assertEquals(1, threads.running)
        threads.endAll()
        assertEquals(20, done.size)
    }

    @Test
    fun nestedWorkNeedsNoSecondPlace() {
        val scheduler = scheduler(processors = 4)
        scope.launch(scheduler.on(WorkPriority.Low)) {
            withContext(scheduler.model()) {
                withContext(scheduler.on(WorkPriority.Normal)) { done += "inner" }
            }
            done += "outer"
        }
        threads.endAll()
        assertEquals(listOf("inner", "outer"), done)
    }

    @Test
    fun longWorkThatYieldsLetsMoreUrgentWorkIn() {
        val scheduler = scheduler(processors = 4)
        scope.launch(scheduler.model()) {
            done += "layer 1"
            yield()
            done += "layer 2"
        }
        launchOn(scheduler.on(WorkPriority.Normal), "sync")
        threads.endAll()
        assertEquals(listOf("layer 1", "sync", "layer 2"), done)
    }

    @Test
    fun easedWorkKeepsToOneTaskUntilTheLastCallerIsDone() {
        val scheduler = scheduler(processors = 12)
        val ends = List(2) { Job() }
        val eased =
            ends.map { end -> scope.launch(Dispatchers.Unconfined) { scheduler.eased { end.join() } } }
        scheduler.fill(WorkPriority.Normal)
        assertEquals(1, threads.running)
        ends.first().complete()
        assertEquals(1, threads.running)
        eased.last().cancel()
        assertEquals(4, threads.running)
    }

    @Test
    fun sharedStepsStayInTheirCallersPlace() {
        val scheduler = scheduler(processors = 4)
        val low = scheduler.on(WorkPriority.Low)
        scope.launch(low) {
            assertSame(low, scheduler.inherited(WorkPriority.High))
            done += "inside"
        }
        scope.launch(Dispatchers.Unconfined, CoroutineStart.UNDISPATCHED) {
            assertSame(scheduler.on(WorkPriority.High), scheduler.inherited(WorkPriority.High))
            assertFalse(CpuScheduler(4, threads).inherited(WorkPriority.High) === low)
            done += "outside"
        }
        threads.endAll()
        assertEquals(setOf("inside", "outside"), done.toSet())
    }
}
