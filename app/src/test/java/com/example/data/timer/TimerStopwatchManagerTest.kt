package com.example.data.timer

import com.example.domain.engine.IslandEventOrchestrator
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerStopwatchManagerTest {

    @Test
    fun `countdown completes at zero`() = runTest {
        var monotonicTimeMs = 0L
        val manager = TimerStopwatchManager(
            scope = this,
            orchestrator = IslandEventOrchestrator(this),
            elapsedRealtime = { monotonicTimeMs }
        )

        manager.startCountdown(1_000L, "Test")
        runCurrent()

        monotonicTimeMs = 250L
        advanceTimeBy(250L)
        runCurrent()
        assertEquals(750L, manager.state.value.currentMs)
        assertTrue(manager.state.value.isRunning)

        monotonicTimeMs = 500L
        advanceTimeBy(250L)
        runCurrent()
        assertEquals(500L, manager.state.value.currentMs)

        monotonicTimeMs = 750L
        advanceTimeBy(250L)
        runCurrent()
        assertEquals(250L, manager.state.value.currentMs)

        monotonicTimeMs = 1_000L
        advanceTimeBy(250L)
        runCurrent()
        assertEquals(0L, manager.state.value.currentMs)
        assertFalse(manager.state.value.isRunning)
        assertTrue(manager.state.value.isFinished)
    }

    @Test
    fun `pause and resume exclude paused time`() = runTest {
        var monotonicTimeMs = 0L
        val manager = TimerStopwatchManager(
            scope = this,
            orchestrator = IslandEventOrchestrator(this),
            elapsedRealtime = { monotonicTimeMs }
        )

        manager.startCountdown(1_000L, "Pause test")
        runCurrent()

        monotonicTimeMs = 250L
        advanceTimeBy(250L)
        runCurrent()
        assertEquals(750L, manager.state.value.currentMs)

        manager.togglePauseResume()
        assertFalse(manager.state.value.isRunning)
        advanceTimeBy(2_000L)
        runCurrent()
        assertEquals(750L, manager.state.value.currentMs)

        manager.togglePauseResume()
        runCurrent()
        monotonicTimeMs = 500L
        advanceTimeBy(250L)
        runCurrent()
        assertEquals(500L, manager.state.value.currentMs)
        assertTrue(manager.state.value.isRunning)
        manager.stopAndClear()
    }

    @Test
    fun `wall clock changes do not affect monotonic countdown time`() = runTest {
        var wallClockTimeMs = 1_000L
        var monotonicTimeMs = 0L
        val manager = TimerStopwatchManager(
            scope = this,
            orchestrator = IslandEventOrchestrator(this),
            elapsedRealtime = { monotonicTimeMs }
        )

        manager.startCountdown(1_000L, "Clock test")
        runCurrent()

        wallClockTimeMs = -86_400_000L
        advanceTimeBy(250L)
        runCurrent()
        assertEquals(-86_400_000L, wallClockTimeMs)
        assertEquals(1_000L, manager.state.value.currentMs)

        monotonicTimeMs = 250L
        advanceTimeBy(250L)
        runCurrent()
        assertEquals(750L, manager.state.value.currentMs)
        manager.stopAndClear()
    }
}
