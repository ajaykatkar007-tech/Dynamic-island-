package com.example.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.DynamicPillApplication
import com.example.MainActivity
import com.example.R
import com.example.domain.model.IslandExpansionState
import com.example.permissions.PermissionManager
import com.example.receivers.BatteryMonitor
import com.example.receivers.BluetoothMonitor
import com.example.receivers.PhoneCallMonitor
import com.example.receivers.VolumeMonitor
import com.example.ui.island.DynamicIslandHost
import com.example.ui.island.IslandCallbacks
import com.example.ui.theme.DynamicPillTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class OverlayWindowService : Service(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    private lateinit var windowManager: WindowManager
    private var overlayView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private var batteryMonitor: BatteryMonitor? = null
    private var bluetoothMonitor: BluetoothMonitor? = null
    private var phoneCallMonitor: PhoneCallMonitor? = null
    private var volumeMonitor: VolumeMonitor? = null

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        ensureNotificationChannel()
        startForegroundCompat()

        if (!PermissionManager.hasOverlayPermission(this)) {
            stopSelf()
            return
        }

        val app = applicationContext as DynamicPillApplication
        _isServiceRunning.value = true

        attachOverlayWindow(app)
        registerSystemMonitors(app)

        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ISLAND) {
            val app = applicationContext as DynamicPillApplication
            app.appScope.launch {
                app.settingsRepository.update { it.copy(isEnabled = false) }
            }
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateWindowLayoutParams()
    }

    override fun onDestroy() {
        _isServiceRunning.value = false
        batteryMonitor?.unregister(this)
        bluetoothMonitor?.unregister(this)
        phoneCallMonitor?.unregister(this)
        volumeMonitor?.unregister()

        overlayView?.let { view ->
            runCatching { windowManager.removeViewImmediate(view) }
        }
        overlayView = null

        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun attachOverlayWindow(app: DynamicPillApplication) {
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 0
        }
        layoutParams = params

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@OverlayWindowService)
            setViewTreeViewModelStoreOwner(this@OverlayWindowService)
            setViewTreeSavedStateRegistryOwner(this@OverlayWindowService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                val snapshot by app.orchestrator.snapshot.collectAsState()
                val settings by app.settingsRepository.settingsFlow.collectAsState(
                    initial = com.example.domain.model.IslandSettings()
                )
                DynamicPillTheme(darkTheme = true) {
                    DynamicIslandHost(
                        snapshot = snapshot,
                        settings = settings,
                        callbacks = IslandCallbacks(
                            onPillTap = { app.orchestrator.toggleExpanded() },
                            onCollapse = { app.orchestrator.setExpanded(false) },
                            onTogglePlayPause = { app.handleIslandPlayPause() },
                            onSkipNext = { app.handleIslandSkipNext() },
                            onSkipPrevious = { app.handleIslandSkipPrevious() },
                            onToggleTimerPause = { app.timerManager.togglePauseResume() },
                            onStopTimer = { app.timerManager.stopAndClear() },
                            onOpenNotification = { app.handleIslandOpenNotification(it) },
                            onDismissNotification = { app.handleIslandDismissNotification(it) },
                            onToggleCallMute = { app.handleToggleCallMute() },
                            onToggleCallSpeaker = { app.handleToggleCallSpeaker() }
                        ),
                        applyOffsets = false,
                        fitWindowWidth = true
                    )
                }
            }
        }
        composeView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_OUTSIDE) {
                app.orchestrator.setExpanded(false)
                true
            } else {
                false
            }
        }

        overlayView = composeView
        windowManager.addView(composeView, params)

        serviceScope.launch {
            app.orchestrator.snapshot.collect { snap ->
                updateWindowTouchFlags(snap.expansionState == IslandExpansionState.EXPANDED)
            }
        }
        serviceScope.launch {
            app.settingsRepository.settingsFlow.collect { settings ->
                updateWindowPosition(settings.horizontalOffsetDp, settings.verticalOffsetDp)
            }
        }
    }

    private fun updateWindowPosition(horizontalOffsetDp: Float, verticalOffsetDp: Float) {
        val view = overlayView ?: return
        val params = layoutParams ?: return
        val density = resources.displayMetrics.density
        params.x = (horizontalOffsetDp * density).roundToInt()
        params.y = (verticalOffsetDp * density).roundToInt()
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun updateWindowTouchFlags(isExpanded: Boolean) {
        val view = overlayView ?: return
        val params = layoutParams ?: return
        params.flags = if (isExpanded) {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
        } else {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        }
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun updateWindowLayoutParams() {
        val view = overlayView ?: return
        val params = layoutParams ?: return
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun registerSystemMonitors(app: DynamicPillApplication) {
        var latestSettings = com.example.domain.model.IslandSettings()
        serviceScope.launch {
            app.settingsRepository.settingsFlow.collect { latestSettings = it }
        }
        val provider = { latestSettings }

        batteryMonitor = BatteryMonitor(app.orchestrator, provider).also { it.register(this) }
        bluetoothMonitor = BluetoothMonitor(app.orchestrator, provider).also { it.register(this) }
        phoneCallMonitor = PhoneCallMonitor(serviceScope, app.orchestrator, provider).also {
            it.register(this)
        }
        volumeMonitor = VolumeMonitor(this, app.orchestrator, provider).also { it.register() }

        app.mediaSessionRepository.startObserving()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.fgs_channel_name),
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = getString(R.string.fgs_channel_description)
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun startForegroundCompat() {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, OverlayWindowService::class.java).setAction(ACTION_STOP_ISLAND),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle(getString(R.string.fgs_notification_title))
            .setContentText(getString(R.string.fgs_notification_text))
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .addAction(0, getString(R.string.fgs_action_stop), stopIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        private const val CHANNEL_ID = "dynamic_pill_overlay_channel"
        private const val NOTIFICATION_ID = 4041
        const val ACTION_STOP_ISLAND = "com.example.action.STOP_ISLAND"

        private val _isServiceRunning = MutableStateFlow(false)
        val isServiceRunning = _isServiceRunning

        fun start(context: Context) {
            val intent = Intent(context, OverlayWindowService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OverlayWindowService::class.java))
        }
    }
}
