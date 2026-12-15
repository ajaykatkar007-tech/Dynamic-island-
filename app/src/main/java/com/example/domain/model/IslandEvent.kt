package com.example.domain.model

import android.graphics.Bitmap

enum class EventSlot {
    CALL,
    VOLUME,
    BATTERY,
    TIMER,
    BLUETOOTH,
    NOTIFICATION,
    MUSIC
}

enum class IslandExpansionState {
    IDLE,
    COMPACT,
    EXPANDED
}

enum class CallStatus {
    INCOMING,
    ACTIVE,
    ENDED
}

enum class BatteryAlertType {
    AMBIENT,
    CHARGING_CONNECTED,
    CHARGING_DISCONNECTED,
    FULLY_CHARGED,
    LOW_BATTERY
}

enum class NotificationCategory {
    WHATSAPP,
    SMS,
    INSTAGRAM,
    OTHER
}

enum class TimerMode {
    COUNTDOWN,
    STOPWATCH
}

enum class VolumeStreamType {
    MEDIA,
    RING,
    CALL
}

sealed interface IslandEvent {
    val slot: EventSlot
    val priority: Int
    val timestampMs: Long
    val isTransient: Boolean

    data class PhoneCall(
        val callerName: String,
        val phoneNumber: String,
        val status: CallStatus,
        val startedAtMs: Long,
        val elapsedSeconds: Long = 0L,
        val isMuted: Boolean = false,
        val isSpeaker: Boolean = false,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : IslandEvent {
        override val slot: EventSlot = EventSlot.CALL
        override val priority: Int = 100
        override val isTransient: Boolean = status == CallStatus.ENDED
    }

    data class VolumeStatus(
        val streamType: VolumeStreamType,
        val level: Int,
        val maxLevel: Int,
        val isMuted: Boolean,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : IslandEvent {
        override val slot: EventSlot = EventSlot.VOLUME
        override val priority: Int = 90
        override val isTransient: Boolean = true

        val fraction: Float
            get() = if (maxLevel <= 0) 0f else (level.toFloat() / maxLevel.toFloat()).coerceIn(0f, 1f)
    }

    data class BatteryStatus(
        val level: Int,
        val isCharging: Boolean,
        val alertType: BatteryAlertType,
        val temperatureC: Float = 28.0f,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : IslandEvent {
        override val slot: EventSlot = EventSlot.BATTERY
        override val priority: Int = if (alertType == BatteryAlertType.AMBIENT) 15 else 82
        override val isTransient: Boolean = alertType != BatteryAlertType.AMBIENT
    }

    data class TimerStopwatch(
        val mode: TimerMode,
        val label: String,
        val currentMs: Long,
        val totalMs: Long,
        val isRunning: Boolean,
        val isFinished: Boolean = false,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : IslandEvent {
        override val slot: EventSlot = EventSlot.TIMER
        override val priority: Int = 80
        override val isTransient: Boolean = isFinished

        val progress: Float
            get() = when {
                mode == TimerMode.STOPWATCH -> ((currentMs % 60_000L) / 60_000f).coerceIn(0f, 1f)
                totalMs <= 0L -> 0f
                else -> (currentMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            }
    }

    data class BluetoothStatus(
        val deviceName: String,
        val isConnected: Boolean,
        val batteryPercent: Int? = null,
        val deviceTypeLabel: String = "Audio",
        override val timestampMs: Long = System.currentTimeMillis()
    ) : IslandEvent {
        override val slot: EventSlot = EventSlot.BLUETOOTH
        override val priority: Int = 75
        override val isTransient: Boolean = true
    }

    data class NotificationAlert(
        val notificationKey: String,
        val packageName: String,
        val appName: String,
        val category: NotificationCategory,
        val title: String,
        val message: String,
        val appIcon: Bitmap? = null,
        val canOpenApp: Boolean = false,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : IslandEvent {
        override val slot: EventSlot = EventSlot.NOTIFICATION
        override val priority: Int = 70
        override val isTransient: Boolean = true
    }

    data class MusicPlayback(
        val packageName: String,
        val appName: String,
        val trackTitle: String,
        val artist: String,
        val album: String = "",
        val isPlaying: Boolean,
        val positionMs: Long,
        val durationMs: Long,
        val albumArt: Bitmap? = null,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : IslandEvent {
        override val slot: EventSlot = EventSlot.MUSIC
        override val priority: Int = 60
        override val isTransient: Boolean = false

        val progress: Float
            get() = if (durationMs <= 0L) 0f else (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }
}

data class IslandSnapshot(
    val primaryEvent: IslandEvent? = null,
    val secondaryEvent: IslandEvent? = null,
    val expansionState: IslandExpansionState = IslandExpansionState.IDLE,
    val activeEventsCount: Int = 0
)
