package com.example

import com.example.domain.engine.IslandEventOrchestrator
import com.example.domain.model.CallStatus
import com.example.domain.model.EventSlot
import com.example.domain.model.IslandEvent
import com.example.domain.model.IslandExpansionState
import com.example.domain.model.IslandSettings
import com.example.domain.model.TimerMode
import com.example.domain.model.VolumeStreamType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IslandEventOrchestratorTest {

    @Test
    fun `priority ordering selects phone call over music and exposes secondary split badge`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val orchestrator = IslandEventOrchestrator(TestScope(dispatcher))

        orchestrator.postEvent(
            IslandEvent.MusicPlayback(
                packageName = "com.spotify.music",
                appName = "Spotify",
                trackTitle = "Track A",
                artist = "Artist A",
                isPlaying = true,
                positionMs = 10_000L,
                durationMs = 180_000L
            )
        )
        orchestrator.postEvent(
            IslandEvent.PhoneCall(
                callerName = "Alex",
                phoneNumber = "1234",
                status = CallStatus.ACTIVE,
                startedAtMs = 1000L,
                elapsedSeconds = 5L
            )
        )

        val snap = orchestrator.snapshot.value
        assertEquals(IslandExpansionState.COMPACT, snap.expansionState)
        assertTrue(snap.primaryEvent is IslandEvent.PhoneCall)
        assertTrue(snap.secondaryEvent is IslandEvent.MusicPlayback)
        assertEquals(2, snap.activeEventsCount)
    }

    @Test
    fun `transient volume alert auto dismisses and falls back to timer`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val orchestrator = IslandEventOrchestrator(TestScope(dispatcher))

        orchestrator.postEvent(
            IslandEvent.TimerStopwatch(
                mode = TimerMode.COUNTDOWN,
                label = "Focus",
                currentMs = 60_000L,
                totalMs = 60_000L,
                isRunning = true
            )
        )
        orchestrator.postEvent(
            IslandEvent.VolumeStatus(
                streamType = VolumeStreamType.MEDIA,
                level = 8,
                maxLevel = 15,
                isMuted = false
            )
        )

        assertTrue(orchestrator.snapshot.value.primaryEvent is IslandEvent.VolumeStatus)

        advanceTimeBy(2_500L)
        runCurrent()

        val afterTimeout = orchestrator.snapshot.value
        assertTrue(afterTimeout.primaryEvent is IslandEvent.TimerStopwatch)
        assertNull(afterTimeout.secondaryEvent)
    }

    @Test
    fun `disabling module removes its active event from orchestrator`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val orchestrator = IslandEventOrchestrator(TestScope(dispatcher))

        orchestrator.postEvent(
            IslandEvent.BluetoothStatus(
                deviceName = "Buds",
                isConnected = true
            )
        )
        assertEquals(1, orchestrator.snapshot.value.activeEventsCount)

        orchestrator.updateSettings(IslandSettings(bluetoothModuleEnabled = false))
        assertEquals(0, orchestrator.snapshot.value.activeEventsCount)
        assertEquals(IslandExpansionState.IDLE, orchestrator.snapshot.value.expansionState)
    }

    @Test
    fun `dismissing slot clears expanded state when no events remain`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val orchestrator = IslandEventOrchestrator(TestScope(dispatcher))

        orchestrator.postEvent(
            IslandEvent.TimerStopwatch(
                mode = TimerMode.STOPWATCH,
                label = "Watch",
                currentMs = 4_000L,
                totalMs = 0L,
                isRunning = true
            )
        )
        orchestrator.setExpanded(true)
        assertEquals(IslandExpansionState.EXPANDED, orchestrator.snapshot.value.expansionState)

        orchestrator.dismissSlot(EventSlot.TIMER)
        assertEquals(IslandExpansionState.IDLE, orchestrator.snapshot.value.expansionState)
    }
}
