package com.example.receivers

import android.annotation.SuppressLint
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.example.domain.engine.IslandEventOrchestrator
import com.example.domain.model.IslandEvent
import com.example.domain.model.IslandSettings
import com.example.permissions.PermissionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BluetoothTelemetry(
    val lastDeviceName: String = "No device connected",
    val isConnected: Boolean = false
)

class BluetoothMonitor(
    private val orchestrator: IslandEventOrchestrator,
    private val settingsProvider: () -> IslandSettings
) {
    private val _telemetry = MutableStateFlow(BluetoothTelemetry())
    val telemetry: StateFlow<BluetoothTelemetry> = _telemetry.asStateFlow()

    private var isRegistered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (context == null || intent == null) return
            handleIntent(context, intent)
        }
    }

    fun register(context: Context) {
        if (isRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
            addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
        }
        context.registerReceiver(receiver, filter)
        isRegistered = true
    }

    fun unregister(context: Context) {
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(receiver) }
        isRegistered = false
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun handleIntent(context: Context, intent: Intent) {
        val settings = settingsProvider()
        val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }

        val deviceName = if (device != null && PermissionManager.hasBluetoothConnectPermission(context)) {
            runCatching { device.name }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Bluetooth Accessory"
        } else {
            "Bluetooth Accessory"
        }

        val connected: Boolean? = when (intent.action) {
            BluetoothDevice.ACTION_ACL_CONNECTED -> true
            BluetoothDevice.ACTION_ACL_DISCONNECTED -> false
            BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED,
            BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED -> {
                when (intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1)) {
                    BluetoothProfile.STATE_CONNECTED -> true
                    BluetoothProfile.STATE_DISCONNECTED -> false
                    else -> null
                }
            }
            else -> null
        }

        if (connected == null) return

        _telemetry.value = BluetoothTelemetry(
            lastDeviceName = deviceName,
            isConnected = connected
        )

        if (!settings.bluetoothModuleEnabled) return

        orchestrator.postEvent(
            IslandEvent.BluetoothStatus(
                deviceName = deviceName,
                isConnected = connected,
                deviceTypeLabel = "Bluetooth Audio"
            )
        )
    }
}
