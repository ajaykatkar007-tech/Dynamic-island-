package com.example.data.media

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import com.example.domain.engine.IslandEventOrchestrator
import com.example.domain.model.EventSlot
import com.example.domain.model.IslandEvent
import com.example.permissions.PermissionManager
import com.example.services.IslandNotificationListenerService
import com.example.utils.BitmapUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MediaSessionRepository(
    private val context: Context,
    private val scope: CoroutineScope,
    private val orchestrator: IslandEventOrchestrator
) {
    private val mediaSessionManager: MediaSessionManager? =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager

    private val componentName by lazy {
        ComponentName(context, IslandNotificationListenerService::class.java)
    }

    private var activeController: MediaController? = null
    private var progressJob: Job? = null
    private var isListenerRegistered = false

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishCurrentController()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishCurrentController()
        }

        override fun onSessionDestroyed() {
            activeController = null
            progressJob?.cancel()
            orchestrator.dismissSlot(EventSlot.MUSIC)
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            selectController(controllers.orEmpty())
        }

    fun startObserving() {
        if (!PermissionManager.hasNotificationListenerAccess(context)) return
        val manager = mediaSessionManager ?: return
        try {
            if (!isListenerRegistered) {
                manager.addOnActiveSessionsChangedListener(
                    sessionsChangedListener,
                    componentName,
                    Handler(Looper.getMainLooper())
                )
                isListenerRegistered = true
            }
            val currentSessions = manager.getActiveSessions(componentName)
            selectController(currentSessions)
        } catch (_: SecurityException) {
            isListenerRegistered = false
        }
    }

    fun stopObserving() {
        progressJob?.cancel()
        activeController?.unregisterCallback(controllerCallback)
        activeController = null
        if (isListenerRegistered) {
            runCatching {
                mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
            }
            isListenerRegistered = false
        }
    }

    fun togglePlayPause(): Boolean {
        val controller = activeController ?: return false
        val state = controller.playbackState?.state
        if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
        return true
    }

    fun skipToNext(): Boolean {
        val controller = activeController ?: return false
        controller.transportControls.skipToNext()
        return true
    }

    fun skipToPrevious(): Boolean {
        val controller = activeController ?: return false
        controller.transportControls.skipToPrevious()
        return true
    }

    fun seekTo(positionMs: Long): Boolean {
        val controller = activeController ?: return false
        controller.transportControls.seekTo(positionMs)
        return true
    }

    private fun selectController(controllers: List<MediaController>) {
        val chosen = controllers.firstOrNull {
            val st = it.playbackState?.state
            st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING
        } ?: controllers.firstOrNull()

        if (chosen?.sessionToken != activeController?.sessionToken) {
            activeController?.unregisterCallback(controllerCallback)
            activeController = chosen
            chosen?.registerCallback(controllerCallback, Handler(Looper.getMainLooper()))
        }

        if (chosen == null) {
            progressJob?.cancel()
            orchestrator.dismissSlot(EventSlot.MUSIC)
        } else {
            publishCurrentController()
        }
    }

    private fun publishCurrentController() {
        val controller = activeController ?: return
        val metadata = controller.metadata
        val playbackState = controller.playbackState

        val stateCode = playbackState?.state ?: PlaybackState.STATE_NONE
        if (stateCode == PlaybackState.STATE_NONE || stateCode == PlaybackState.STATE_STOPPED) {
            progressJob?.cancel()
            orchestrator.dismissSlot(EventSlot.MUSIC)
            return
        }

        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "Playing Media"
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: resolveAppName(controller.packageName)
        val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: ""
        val durationMs = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val rawArt = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val safeArt = BitmapUtils.scaleSafeBitmap(rawArt, 160)

        val isPlaying = stateCode == PlaybackState.STATE_PLAYING ||
            stateCode == PlaybackState.STATE_BUFFERING
        val positionMs = playbackState?.position?.coerceAtLeast(0L) ?: 0L

        orchestrator.postEvent(
            IslandEvent.MusicPlayback(
                packageName = controller.packageName,
                appName = resolveAppName(controller.packageName),
                trackTitle = title,
                artist = artist,
                album = album,
                isPlaying = isPlaying,
                positionMs = positionMs,
                durationMs = durationMs,
                albumArt = safeArt
            )
        )

        if (isPlaying && durationMs > 0L) {
            startProgressTicker()
        } else {
            progressJob?.cancel()
        }
    }

    private fun startProgressTicker() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (true) {
                delay(750L)
                val controller = activeController ?: break
                val pb = controller.playbackState ?: break
                if (pb.state != PlaybackState.STATE_PLAYING) break
                publishCurrentController()
            }
        }
    }

    private fun resolveAppName(packageName: String): String {
        return try {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName.substringAfterLast('.')
        }
    }
}
