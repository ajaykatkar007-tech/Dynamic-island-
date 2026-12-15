package com.example

import android.app.Application
import com.example.data.apps.InstalledAppsRepository
import com.example.data.media.MediaSessionRepository
import com.example.data.preferences.SettingsRepository
import com.example.data.timer.TimerStopwatchManager
import com.example.domain.engine.IslandEventOrchestrator
import com.example.domain.model.EventSlot
import com.example.domain.model.IslandEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DynamicPillApplication : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var orchestrator: IslandEventOrchestrator
        private set

    lateinit var timerManager: TimerStopwatchManager
        private set

    lateinit var mediaSessionRepository: MediaSessionRepository
        private set

    lateinit var installedAppsRepository: InstalledAppsRepository
        private set

    var notificationLaunchHandler: ((String) -> Boolean)? = null
    var notificationDismissHandler: ((String) -> Unit)? = null

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
        orchestrator = IslandEventOrchestrator(appScope)
        timerManager = TimerStopwatchManager(appScope, orchestrator)
        mediaSessionRepository = MediaSessionRepository(this, appScope, orchestrator)
        installedAppsRepository = InstalledAppsRepository(this)

        appScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                orchestrator.updateSettings(settings)
            }
        }
    }

    fun handleIslandPlayPause() {
        if (!mediaSessionRepository.togglePlayPause()) {
            val current = orchestrator.snapshot.value.primaryEvent as? IslandEvent.MusicPlayback
                ?: return
            orchestrator.postEvent(current.copy(isPlaying = !current.isPlaying))
        }
    }

    fun handleIslandSkipNext() {
        if (!mediaSessionRepository.skipToNext()) {
            val current = orchestrator.snapshot.value.primaryEvent as? IslandEvent.MusicPlayback
                ?: return
            orchestrator.postEvent(
                current.copy(
                    positionMs = 0L,
                    isPlaying = true,
                    timestampMs = System.currentTimeMillis()
                )
            )
        }
    }

    fun handleIslandSkipPrevious() {
        if (!mediaSessionRepository.skipToPrevious()) {
            val current = orchestrator.snapshot.value.primaryEvent as? IslandEvent.MusicPlayback
                ?: return
            orchestrator.postEvent(current.copy(positionMs = 0L, isPlaying = true))
        }
    }

    fun handleIslandOpenNotification(event: IslandEvent.NotificationAlert) {
        val launched = notificationLaunchHandler?.invoke(event.notificationKey) == true
        if (!launched && event.packageName.isNotBlank()) {
            runCatching {
                packageManager.getLaunchIntentForPackage(event.packageName)?.let { intent ->
                    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                }
            }
        }
        orchestrator.dismissSlot(EventSlot.NOTIFICATION)
    }

    fun handleIslandDismissNotification(event: IslandEvent.NotificationAlert) {
        notificationDismissHandler?.invoke(event.notificationKey)
        orchestrator.dismissSlot(EventSlot.NOTIFICATION)
    }

    fun handleToggleCallMute() {
        val call = orchestrator.snapshot.value.primaryEvent as? IslandEvent.PhoneCall ?: return
        orchestrator.postEvent(call.copy(isMuted = !call.isMuted))
    }

    fun handleToggleCallSpeaker() {
        val call = orchestrator.snapshot.value.primaryEvent as? IslandEvent.PhoneCall ?: return
        orchestrator.postEvent(call.copy(isSpeaker = !call.isSpeaker))
    }
}
