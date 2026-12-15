package com.example.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.example.domain.engine.IslandEventOrchestrator
import com.example.domain.model.BatteryAlertType
import com.example.domain.model.IslandEvent
import com.example.domain.model.IslandSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BatteryTelemetry(
    val level: Int = 100,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val temperatureC: Float = 27.0f
)

class BatteryMonitor(
    private val orchestrator: IslandEventOrchestrator,
    private val settingsProvider: () -> IslandSettings
) {
    private val _telemetry = MutableStateFlow(BatteryTelemetry())
    val telemetry: StateFlow<BatteryTelemetry> = _telemetry.asStateFlow()

    private var lastChargingState: Boolean? = null
    private var notifiedFull = false
    private var notifiedLow = false
    private var isRegistered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            handleIntent(intent)
        }
    }

    fun register(context: Context) {
        if (isRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_BATTERY_LOW)
        }
        val sticky = context.registerReceiver(receiver, filter)
        isRegistered = true
        sticky?.let { handleIntent(it, initialSeed = true) }
    }

    fun unregister(context: Context) {
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(receiver) }
        isRegistered = false
    }

    fun refreshNow(context: Context) {
        val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        sticky?.let { handleIntent(it, initialSeed = true) }
    }

    private fun handleIntent(intent: Intent, initialSeed: Boolean = false) {
        val settings = settingsProvider()
        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED -> {
                val current = _telemetry.value
                lastChargingState = true
                notifiedLow = false
                if (settings.batteryModuleEnabled) {
                    orchestrator.postEvent(
                        IslandEvent.BatteryStatus(
                            level = current.level,
                            isCharging = true,
                            alertType = BatteryAlertType.CHARGING_CONNECTED,
                            temperatureC = current.temperatureC
                        )
                    )
                }
                return
            }

            Intent.ACTION_POWER_DISCONNECTED -> {
                val current = _telemetry.value
                lastChargingState = false
                notifiedFull = false
                if (settings.batteryModuleEnabled) {
                    orchestrator.postEvent(
                        IslandEvent.BatteryStatus(
                            level = current.level,
                            isCharging = false,
                            alertType = BatteryAlertType.CHARGING_DISCONNECTED,
                            temperatureC = current.temperatureC
                        )
                    )
                }
                return
            }
        }

        val levelRaw = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scaleRaw = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val pct = if (levelRaw >= 0 && scaleRaw > 0) {
            ((levelRaw * 100f) / scaleRaw).toInt().coerceIn(0, 100)
        } else {
            _telemetry.value.level
        }
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val isCharging = plugged != 0 ||
            status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val isFull = status == BatteryManager.BATTERY_STATUS_FULL || (isCharging && pct >= 100)
        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 270)
        val tempC = tempTenths / 10f

        _telemetry.value = BatteryTelemetry(
            level = pct,
            isCharging = isCharging,
            isFull = isFull,
            temperatureC = tempC
        )

        if (!settings.batteryModuleEnabled) return

        val prevCharging = lastChargingState
        lastChargingState = isCharging

        if (!initialSeed && prevCharging != null && prevCharging != isCharging) {
            val alertType = if (isCharging) {
                BatteryAlertType.CHARGING_CONNECTED
            } else {
                BatteryAlertType.CHARGING_DISCONNECTED
            }
            orchestrator.postEvent(
                IslandEvent.BatteryStatus(
                    level = pct,
                    isCharging = isCharging,
                    alertType = alertType,
                    temperatureC = tempC
                )
            )
            return
        }

        if (isFull && !notifiedFull && !initialSeed) {
            notifiedFull = true
            orchestrator.postEvent(
                IslandEvent.BatteryStatus(
                    level = pct,
                    isCharging = true,
                    alertType = BatteryAlertType.FULLY_CHARGED,
                    temperatureC = tempC
                )
            )
        } else if (!isCharging && pct <= settings.lowBatteryThreshold && !notifiedLow && !initialSeed) {
            notifiedLow = true
            orchestrator.postEvent(
                IslandEvent.BatteryStatus(
                    level = pct,
                    isCharging = false,
                    alertType = BatteryAlertType.LOW_BATTERY,
                    temperatureC = tempC
                )
            )
        }

        if (pct > settings.lowBatteryThreshold + 2) {
            notifiedLow = false
        }
        if (!isFull) {
            notifiedFull = false
        }
    }
}
