package com.example.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.telephony.TelephonyManager
import com.example.domain.engine.IslandEventOrchestrator
import com.example.domain.model.CallStatus
import com.example.domain.model.EventSlot
import com.example.domain.model.IslandEvent
import com.example.domain.model.IslandSettings
import com.example.permissions.PermissionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PhoneCallMonitor(
    private val scope: CoroutineScope,
    private val orchestrator: IslandEventOrchestrator,
    private val settingsProvider: () -> IslandSettings
) {
    private var isRegistered = false
    private var activeCallJob: Job? = null
    private var callStartTimeMs: Long = 0L
    private var lastCallerName: String = "Active Call"
    private var lastNumber: String = ""
    private var currentCallStatus: CallStatus? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (context == null || intent == null) return
            if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return
            if (!PermissionManager.hasPhoneStatePermission(context)) return
            if (!settingsProvider().callsModuleEnabled) return

            val stateStr = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
            @Suppress("DEPRECATION")
            val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)
                ?.takeIf { it.isNotBlank() }

            when (stateStr) {
                TelephonyManager.EXTRA_STATE_RINGING -> {
                    activeCallJob?.cancel()
                    currentCallStatus = CallStatus.INCOMING
                    lastNumber = incomingNumber ?: ""
                    lastCallerName = incomingNumber ?: "Incoming Call"
                    callStartTimeMs = System.currentTimeMillis()
                    orchestrator.postEvent(
                        IslandEvent.PhoneCall(
                            callerName = lastCallerName,
                            phoneNumber = lastNumber,
                            status = CallStatus.INCOMING,
                            startedAtMs = callStartTimeMs
                        )
                    )
                }

                TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                    if (currentCallStatus != CallStatus.ACTIVE) {
                        val previousCallStatus = currentCallStatus
                        currentCallStatus = CallStatus.ACTIVE
                        callStartTimeMs = System.currentTimeMillis()
                        val identity = resolveActiveCallIdentity(
                            previousStatus = previousCallStatus,
                            lastCallerName = lastCallerName,
                            lastNumber = lastNumber,
                            incomingNumber = incomingNumber
                        )
                        lastCallerName = identity.first
                        lastNumber = identity.second
                        startCallDurationTicker()
                    }
                }

                TelephonyManager.EXTRA_STATE_IDLE -> {
                    if (currentCallStatus != null) {
                        activeCallJob?.cancel()
                        val elapsed = ((System.currentTimeMillis() - callStartTimeMs) / 1000L)
                            .coerceAtLeast(0L)
                        currentCallStatus = null
                        orchestrator.postEvent(
                            IslandEvent.PhoneCall(
                                callerName = lastCallerName,
                                phoneNumber = lastNumber,
                                status = CallStatus.ENDED,
                                startedAtMs = callStartTimeMs,
                                elapsedSeconds = elapsed
                            )
                        )
                        lastCallerName = "Active Call"
                        lastNumber = ""
                    } else {
                        orchestrator.dismissSlot(EventSlot.CALL)
                    }
                }
            }
        }
    }

    fun register(context: Context) {
        if (isRegistered) return
        val filter = IntentFilter(TelephonyManager.ACTION_PHONE_STATE_CHANGED)
        context.registerReceiver(receiver, filter)
        isRegistered = true
    }

    fun unregister(context: Context) {
        activeCallJob?.cancel()
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(receiver) }
        isRegistered = false
    }

    private fun startCallDurationTicker() {
        activeCallJob?.cancel()
        activeCallJob = scope.launch {
            while (currentCallStatus == CallStatus.ACTIVE) {
                val elapsed = ((System.currentTimeMillis() - callStartTimeMs) / 1000L)
                    .coerceAtLeast(0L)
                orchestrator.postEvent(
                    IslandEvent.PhoneCall(
                        callerName = lastCallerName,
                        phoneNumber = lastNumber,
                        status = CallStatus.ACTIVE,
                        startedAtMs = callStartTimeMs,
                        elapsedSeconds = elapsed
                    )
                )
                delay(1_000L)
            }
        }
    }
}


internal fun resolveActiveCallIdentity(
    previousStatus: CallStatus?,
    lastCallerName: String,
    lastNumber: String,
    incomingNumber: String?
): Pair<String, String> {
    return when {
        lastCallerName == "Incoming Call" && incomingNumber != null ->
            incomingNumber to incomingNumber
        previousStatus == null -> {
            val caller = incomingNumber ?: "Active Call"
            caller to (incomingNumber ?: "")
        }
        else -> lastCallerName to lastNumber
    }
}
