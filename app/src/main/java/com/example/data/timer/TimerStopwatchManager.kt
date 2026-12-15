package com.example.data.timer

import com.example.domain.engine.IslandEventOrchestrator
import com.example.domain.model.EventSlot
import com.example.domain.model.IslandEvent
import com.example.domain.model.TimerMode
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TimerUiState(
    val isActive: Boolean = false,
    val mode: TimerMode = TimerMode.COUNTDOWN,
    val label: String = "Focus Timer",
    val currentMs: Long = 0L,
    val totalMs: Long = 0L,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false
)

class TimerStopwatchManager(
    private val scope: CoroutineScope,
    private val orchestrator: IslandEventOrchestrator,
    private val elapsedRealtime: () -> Long = { SystemClock.elapsedRealtime() }
) {
    private var tickJob: Job? = null
    private var lastTickElapsedMs: Long = 0L

    private val _state = MutableStateFlow(TimerUiState())
    val state: StateFlow<TimerUiState> = _state.asStateFlow()

    fun startCountdown(durationMs: Long, label: String = "Timer") {
        tickJob?.cancel()
        val safeDuration = durationMs.coerceAtLeast(1_000L)
        _state.value = TimerUiState(
            isActive = true,
            mode = TimerMode.COUNTDOWN,
            label = label,
            currentMs = safeDuration,
            totalMs = safeDuration,
            isRunning = true,
            isFinished = false
        )
        publishToOrchestrator()
        startLoop()
    }

    fun startStopwatch(label: String = "Stopwatch") {
        tickJob?.cancel()
        _state.value = TimerUiState(
            isActive = true,
            mode = TimerMode.STOPWATCH,
            label = label,
            currentMs = 0L,
            totalMs = 0L,
            isRunning = true,
            isFinished = false
        )
        publishToOrchestrator()
        startLoop()
    }

    fun togglePauseResume() {
        val current = _state.value
        if (!current.isActive) return
        if (current.isFinished) {
            stopAndClear()
            return
        }
        val nextRunning = !current.isRunning
        _state.value = current.copy(isRunning = nextRunning)
        publishToOrchestrator()
        if (nextRunning) {
            startLoop()
        } else {
            tickJob?.cancel()
        }
    }

    fun stopAndClear() {
        tickJob?.cancel()
        _state.value = TimerUiState()
        orchestrator.dismissSlot(EventSlot.TIMER)
    }

    private fun startLoop() {
        tickJob?.cancel()
        lastTickElapsedMs = elapsedRealtime()
        tickJob = scope.launch {
            while (_state.value.isActive && _state.value.isRunning) {
                delay(250L)
                val now = elapsedRealtime()
                val delta = (now - lastTickElapsedMs).coerceAtLeast(0L)
                lastTickElapsedMs = now

                val cur = _state.value
                if (cur.mode == TimerMode.COUNTDOWN) {
                    val remaining = (cur.currentMs - delta).coerceAtLeast(0L)
                    if (remaining == 0L) {
                        _state.value = cur.copy(
                            currentMs = 0L,
                            isRunning = false,
                            isFinished = true
                        )
                        publishToOrchestrator()
                        break
                    } else {
                        _state.value = cur.copy(currentMs = remaining)
                        publishToOrchestrator()
                    }
                } else {
                    _state.value = cur.copy(currentMs = cur.currentMs + delta)
                    publishToOrchestrator()
                }
            }
        }
    }

    private fun publishToOrchestrator() {
        val cur = _state.value
        if (!cur.isActive) return
        orchestrator.postEvent(
            IslandEvent.TimerStopwatch(
                mode = cur.mode,
                label = cur.label,
                currentMs = cur.currentMs,
                totalMs = cur.totalMs,
                isRunning = cur.isRunning,
                isFinished = cur.isFinished
            )
        )
    }
}
