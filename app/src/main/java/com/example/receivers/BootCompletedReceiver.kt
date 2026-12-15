package com.example.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.DynamicPillApplication
import com.example.permissions.PermissionManager
import com.example.services.OverlayWindowService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_LOCKED_BOOT_COMPLETED
        ) {
            return
        }

        val pendingResult = goAsync()
        val app = context.applicationContext as? DynamicPillApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        app.appScope.launch {
            try {
                val settings = app.settingsRepository.settingsFlow.first()
                if (settings.startOnBoot &&
                    settings.isEnabled &&
                    PermissionManager.hasOverlayPermission(context)
                ) {
                    OverlayWindowService.start(context)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
