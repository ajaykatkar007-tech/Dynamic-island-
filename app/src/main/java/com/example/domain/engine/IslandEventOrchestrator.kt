package com.example.domain.engine

import com.example.domain.model.EventSlot
import com.example.domain.model.IslandEvent
import com.example.domain.model.IslandExpansionState
import com.example.domain.model.IslandSettings
import com.example.domain.model.IslandSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class IslandEventOrchestrator(
    private val scope: CoroutineScope
) {
    private val activeEvents = ConcurrentHashMap<EventSlot, IslandEvent>()
    private val dismissJobs = ConcurrentHashMap<EventSlot, Job>()
    private var currentSettings = IslandSettings()
    private var userExpanded = false

    private val _snapshot = MutableStateFlow(IslandSnapshot())
    val snapshot: StateFlow<IslandSnapshot> = _snapshot.asStateFlow()

    fun updateSettings(settings: IslandSettings) {
        currentSettings = settings
        val iterator = activeEvents.keys.iterator()
        while (iterator.hasNext()) {
            val slot = iterator.next()
            if (!settings.isSlotEnabled(slot)) {
                dismissJobs.remove(slot)?.cancel()
                iterator.remove()
            }
        }
        recomputeSnapshot()
    }

    fun postEvent(event: IslandEvent, autoDismissMs: Long? = defaultTimeoutFor(event)) {
        if (!currentSettings.isSlotEnabled(event.slot)) return

        dismissJobs.remove(event.slot)?.cancel()
        activeEvents[event.slot] = event

        if (autoDismissMs != null && autoDismissMs > 0L) {
            dismissJobs[event.slot] = scope.launch {
                delay(autoDismissMs)
                dismissSlot(event.slot)
            }
        }
        recomputeSnapshot()
    }

    fun dismissSlot(slot: EventSlot) {
        dismissJobs.remove(slot)?.cancel()
        val removed = activeEvents.remove(slot)
        if (removed != null) {
            if (activeEvents.isEmpty()) {
                userExpanded = false
            }
            recomputeSnapshot()
        }
    }

    fun setExpanded(expanded: Boolean) {
        val hasPrimary = activeEvents.isNotEmpty()
        userExpanded = expanded && hasPrimary
        recomputeSnapshot()
    }

    fun toggleExpanded() {
        if (activeEvents.isEmpty()) {
            userExpanded = false
        } else {
            userExpanded = !userExpanded
        }
        recomputeSnapshot()
    }

    fun clearAll() {
        dismissJobs.values.forEach { it.cancel() }
        dismissJobs.clear()
        activeEvents.clear()
        userExpanded = false
        recomputeSnapshot()
    }

    private fun recomputeSnapshot() {
        val sorted = activeEvents.values.sortedWith(
            compareByDescending<IslandEvent> { it.priority }
                .thenByDescending { it.timestampMs }
        )

        val primary = sorted.firstOrNull()
        val secondary = sorted.drop(1).firstOrNull { candidate ->
            candidate.slot != primary?.slot &&
                candidate !is IslandEvent.BatteryStatus
        } ?: sorted.drop(1).firstOrNull()

        val expansion = when {
            primary == null -> IslandExpansionState.IDLE
            userExpanded -> IslandExpansionState.EXPANDED
            else -> IslandExpansionState.COMPACT
        }

        _snapshot.value = IslandSnapshot(
            primaryEvent = primary,
            secondaryEvent = if (expansion == IslandExpansionState.EXPANDED) null else secondary,
            expansionState = expansion,
            activeEventsCount = sorted.size
        )
    }

    private fun defaultTimeoutFor(event: IslandEvent): Long? = when (event) {
        is IslandEvent.VolumeStatus -> 2_200L
        is IslandEvent.BluetoothStatus -> 3_500L
        is IslandEvent.NotificationAlert -> 5_000L
        is IslandEvent.BatteryStatus -> if (event.isTransient) 4_000L else null
        is IslandEvent.PhoneCall -> if (event.isTransient) 2_500L else null
        is IslandEvent.TimerStopwatch -> if (event.isFinished) 6_000L else null
        is IslandEvent.MusicPlayback -> null
    }
}
