package com.example.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import com.example.domain.engine.IslandEventOrchestrator
import com.example.domain.model.IslandEvent
import com.example.domain.model.IslandSettings
import com.example.domain.model.VolumeStreamType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class VolumeTelemetry(
    val mediaLevel: Int = 5,
    val mediaMax: Int = 15,
    val isMuted: Boolean = false
)

class VolumeMonitor(
    private val context: Context,
    private val orchestrator: IslandEventOrchestrator,
    private val settingsProvider: () -> IslandSettings
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val _telemetry = MutableStateFlow(readMediaSnapshot())
    val telemetry: StateFlow<VolumeTelemetry> = _telemetry.asStateFlow()

    private var lastMediaVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
    private var lastRingVol = audioManager.getStreamVolume(AudioManager.STREAM_RING)
    private var lastCallVol = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL)
    private var isRegistered = false

    private val contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            checkAndEmitChanges()
        }
    }

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            checkAndEmitChanges()
        }
    }

    fun register() {
        if (isRegistered) return
        lastMediaVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        lastRingVol = audioManager.getStreamVolume(AudioManager.STREAM_RING)
        lastCallVol = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL)
        _telemetry.value = readMediaSnapshot()

        context.contentResolver.registerContentObserver(
            Settings.System.CONTENT_URI,
            true,
            contentObserver
        )
        context.registerReceiver(
            volumeReceiver,
            IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        )
        isRegistered = true
    }

    fun unregister() {
        if (!isRegistered) return
        runCatching { context.contentResolver.unregisterContentObserver(contentObserver) }
        runCatching { context.unregisterReceiver(volumeReceiver) }
        isRegistered = false
    }

    private fun checkAndEmitChanges() {
        val media = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val ring = audioManager.getStreamVolume(AudioManager.STREAM_RING)
        val call = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL)

        _telemetry.value = readMediaSnapshot()

        if (!settingsProvider().volumeModuleEnabled) {
            lastMediaVol = media
            lastRingVol = ring
            lastCallVol = call
            return
        }

        when {
            media != lastMediaVol -> {
                lastMediaVol = media
                emit(VolumeStreamType.MEDIA, AudioManager.STREAM_MUSIC, media)
            }
            call != lastCallVol -> {
                lastCallVol = call
                emit(VolumeStreamType.CALL, AudioManager.STREAM_VOICE_CALL, call)
            }
            ring != lastRingVol -> {
                lastRingVol = ring
                emit(VolumeStreamType.RING, AudioManager.STREAM_RING, ring)
            }
        }
    }

    private fun emit(type: VolumeStreamType, stream: Int, level: Int) {
        val max = audioManager.getStreamMaxVolume(stream).coerceAtLeast(1)
        orchestrator.postEvent(
            IslandEvent.VolumeStatus(
                streamType = type,
                level = level,
                maxLevel = max,
                isMuted = level == 0
            )
        )
    }

    private fun readMediaSnapshot(): VolumeTelemetry {
        val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        return VolumeTelemetry(mediaLevel = cur, mediaMax = max, isMuted = cur == 0)
    }
}
