package com.example.presentation

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.DynamicPillApplication
import com.example.data.apps.AppFilterItem
import com.example.data.timer.TimerUiState
import com.example.domain.model.AppThemeMode
import com.example.domain.model.BatteryAlertType
import com.example.domain.model.CallStatus
import com.example.domain.model.IslandEvent
import com.example.domain.model.IslandSettings
import com.example.domain.model.IslandSnapshot
import com.example.domain.model.IslandThemeMode
import com.example.domain.model.NotificationCategory
import com.example.domain.model.NotificationPrivacyMode
import com.example.domain.model.VolumeStreamType
import com.example.permissions.PermissionManager
import com.example.permissions.PermissionSummary
import com.example.receivers.BatteryTelemetry
import com.example.services.OverlayWindowService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DynamicPillApplication

    val settings: StateFlow<IslandSettings> = app.settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, IslandSettings())

    val snapshot: StateFlow<IslandSnapshot> = app.orchestrator.snapshot
    val timerState: StateFlow<TimerUiState> = app.timerManager.state
    val isOverlayRunning: StateFlow<Boolean> = OverlayWindowService.isServiceRunning

    private val _permissions = MutableStateFlow(PermissionManager.getSummary(app))
    val permissions: StateFlow<PermissionSummary> = _permissions.asStateFlow()

    private val _batteryTelemetry = MutableStateFlow(readStickyBattery())
    val batteryTelemetry: StateFlow<BatteryTelemetry> = _batteryTelemetry.asStateFlow()

    private val _selectableApps = MutableStateFlow<List<AppFilterItem>>(emptyList())
    val selectableApps: StateFlow<List<AppFilterItem>> = _selectableApps.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        refreshAppsList()
        syncOverlayServiceWithSettings()
    }

    fun refreshState() {
        _permissions.value = PermissionManager.getSummary(app)
        _batteryTelemetry.value = readStickyBattery()
        if (PermissionManager.hasNotificationListenerAccess(app)) {
            app.mediaSessionRepository.startObserving()
        }
        syncOverlayServiceWithSettings()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun setIslandEnabled(enabled: Boolean): Boolean {
        if (enabled && !PermissionManager.hasOverlayPermission(app)) {
            _statusMessage.value = "Grant 'Display over other apps' permission to launch the floating overlay."
            return false
        }
        viewModelScope.launch {
            app.settingsRepository.update { it.copy(isEnabled = enabled) }
            if (enabled) {
                OverlayWindowService.start(app)
            } else {
                OverlayWindowService.stop(app)
            }
        }
        return true
    }

    fun updateSettings(transform: (IslandSettings) -> IslandSettings) {
        viewModelScope.launch {
            app.settingsRepository.update(transform)
        }
    }

    fun togglePackageAllowed(packageName: String) {
        updateSettings { current ->
            val updated = current.allowedPackages.toMutableSet()
            if (updated.contains(packageName)) {
                updated.remove(packageName)
            } else {
                updated.add(packageName)
            }
            current.copy(allowedPackages = updated)
        }
    }

    fun setIslandTheme(theme: IslandThemeMode) = updateSettings { it.copy(islandTheme = theme) }
    fun setAppTheme(theme: AppThemeMode) = updateSettings { it.copy(appTheme = theme) }
    fun setPrivacyMode(mode: NotificationPrivacyMode) = updateSettings { it.copy(privacyMode = mode) }

    fun resetDimensions() {
        updateSettings {
            it.copy(
                pillWidthDp = 128f,
                pillHeightDp = 36f,
                horizontalOffsetDp = 0f,
                verticalOffsetDp = 10f,
                animationSpeed = 1.0f
            )
        }
    }

    // Island Controls
    fun onIslandTap() = app.orchestrator.toggleExpanded()
    fun onIslandCollapse() = app.orchestrator.setExpanded(false)
    fun onTogglePlayPause() = app.handleIslandPlayPause()
    fun onSkipNext() = app.handleIslandSkipNext()
    fun onSkipPrevious() = app.handleIslandSkipPrevious()
    fun onToggleTimerPause() = app.timerManager.togglePauseResume()
    fun onStopTimer() = app.timerManager.stopAndClear()
    fun onOpenNotification(alert: IslandEvent.NotificationAlert) = app.handleIslandOpenNotification(alert)
    fun onDismissNotification(alert: IslandEvent.NotificationAlert) = app.handleIslandDismissNotification(alert)
    fun onToggleCallMute() = app.handleToggleCallMute()
    fun onToggleCallSpeaker() = app.handleToggleCallSpeaker()

    // Timer controls
    fun startCountdown(minutes: Int) {
        app.timerManager.startCountdown(minutes * 60_000L, "$minutes Min Timer")
    }

    fun startStopwatch() {
        app.timerManager.startStopwatch("Stopwatch")
    }

    // Interactive Sandbox Triggers for verifying every module immediately
    fun triggerBatteryDemo() {
        val tel = readStickyBattery()
        _batteryTelemetry.value = tel
        app.orchestrator.postEvent(
            IslandEvent.BatteryStatus(
                level = tel.level,
                isCharging = true,
                alertType = if (tel.level >= 100) BatteryAlertType.FULLY_CHARGED else BatteryAlertType.CHARGING_CONNECTED,
                temperatureC = tel.temperatureC
            )
        )
    }

    fun triggerMusicDemo() {
        app.orchestrator.postEvent(
            IslandEvent.MusicPlayback(
                packageName = "com.spotify.music",
                appName = "Music Preview",
                trackTitle = "Midnight Horizon",
                artist = "Glass Echoes",
                album = "Obsidian Waves",
                isPlaying = true,
                positionMs = 74_000L,
                durationMs = 218_000L
            )
        )
    }

    fun triggerNotificationDemo() {
        val privacy = settings.value.privacyMode
        val (title, body) = when (privacy) {
            NotificationPrivacyMode.FULL_CONTENT -> "Alex Morgan" to "Hey! Are we still on for coffee at 5?"
            NotificationPrivacyMode.SENDER_ONLY -> "Alex Morgan" to "New message · Content hidden"
            NotificationPrivacyMode.HIDE_CONTENT -> "WhatsApp" to "Notification received"
        }
        app.orchestrator.postEvent(
            IslandEvent.NotificationAlert(
                notificationKey = "preview_whatsapp_${System.currentTimeMillis()}",
                packageName = "com.whatsapp",
                appName = "WhatsApp",
                category = NotificationCategory.WHATSAPP,
                title = title,
                message = body,
                canOpenApp = false
            )
        )
    }

    fun triggerCallDemo() {
        app.orchestrator.postEvent(
            IslandEvent.PhoneCall(
                callerName = "Maya Lin",
                phoneNumber = "+1 (415) 555-0194",
                status = CallStatus.ACTIVE,
                startedAtMs = System.currentTimeMillis() - 42_000L,
                elapsedSeconds = 42L
            ),
            autoDismissMs = 7_000L
        )
    }

    fun triggerBluetoothDemo() {
        app.orchestrator.postEvent(
            IslandEvent.BluetoothStatus(
                deviceName = "Studio Buds Pro",
                isConnected = true,
                batteryPercent = 92,
                deviceTypeLabel = "Bluetooth Audio"
            )
        )
    }

    fun triggerVolumeDemo() {
        val audio = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val cur = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        app.orchestrator.postEvent(
            IslandEvent.VolumeStatus(
                streamType = VolumeStreamType.MEDIA,
                level = cur,
                maxLevel = max,
                isMuted = cur == 0
            )
        )
    }

    fun clearIslandEvents() {
        app.timerManager.stopAndClear()
        app.orchestrator.clearAll()
    }

    private fun refreshAppsList() {
        viewModelScope.launch {
            _selectableApps.value = app.installedAppsRepository.getSelectableApps()
        }
    }

    private fun syncOverlayServiceWithSettings() {
        val cur = settings.value
        if (cur.isEnabled &&
            PermissionManager.hasOverlayPermission(app) &&
            !OverlayWindowService.isServiceRunning.value
        ) {
            OverlayWindowService.start(app)
        }
    }

    private fun readStickyBattery(): BatteryTelemetry {
        val intent = app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return BatteryTelemetry()
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val pct = ((level * 100f) / scale).toInt().coerceIn(0, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val charging = plugged != 0 ||
            status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempC = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 270) / 10f
        return BatteryTelemetry(
            level = pct,
            isCharging = charging,
            isFull = status == BatteryManager.BATTERY_STATUS_FULL,
            temperatureC = tempC
        )
    }
}
