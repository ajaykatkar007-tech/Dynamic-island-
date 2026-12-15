package com.example.services

import android.app.Notification
import android.app.PendingIntent
import android.content.pm.PackageManager
import android.provider.Telephony
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.DynamicPillApplication
import com.example.domain.model.IslandEvent
import com.example.domain.model.IslandSettings
import com.example.domain.model.NotificationCategory
import com.example.domain.model.NotificationPrivacyMode
import com.example.utils.BitmapUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class IslandNotificationListenerService : NotificationListenerService() {

    private val pendingIntents = ConcurrentHashMap<String, PendingIntent>()
    private var settingsJob: kotlinx.coroutines.Job? = null
    @Volatile
    private var latestSettings = IslandSettings()

    override fun onListenerConnected() {
        super.onListenerConnected()
        val app = applicationContext as? DynamicPillApplication ?: return
        app.mediaSessionRepository.startObserving()

        app.notificationLaunchHandler = { key ->
            val pi = pendingIntents[key]
            if (pi != null) {
                runCatching { pi.send() }.isSuccess
            } else {
                false
            }
        }
        app.notificationDismissHandler = { key ->
            pendingIntents.remove(key)
            runCatching { cancelNotification(key) }
        }

        settingsJob?.cancel()
        settingsJob = app.appScope.launch {
            app.settingsRepository.settingsFlow.collect { latestSettings = it }
        }
    }

    override fun onListenerDisconnected() {
        settingsJob?.cancel()
        settingsJob = null
        val app = applicationContext as? DynamicPillApplication
        app?.mediaSessionRepository?.stopObserving()
        app?.notificationLaunchHandler = null
        app?.notificationDismissHandler = null
        pendingIntents.clear()
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName == packageName) return

        val notif = sbn.notification ?: return
        if ((notif.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return
        if (sbn.isOngoing && notif.category != Notification.CATEGORY_MESSAGE) return

        val app = applicationContext as? DynamicPillApplication ?: return
        val settings = latestSettings
        if (!settings.notificationsModuleEnabled) return

        if (settings.filterAllNotifications && !settings.allowedPackages.contains(sbn.packageName)) {
            return
        }

        val extras = notif.extras ?: return
        val rawTitle = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val rawText = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()

        if (rawTitle.isBlank() && rawText.isBlank()) return

        val appName = resolveAppLabel(sbn.packageName)
        val category = classifyPackage(sbn.packageName)

        val (finalTitle, finalMessage) = when (settings.privacyMode) {
            NotificationPrivacyMode.FULL_CONTENT -> Pair(
                rawTitle.ifBlank { appName },
                rawText
            )
            NotificationPrivacyMode.SENDER_ONLY -> Pair(
                rawTitle.ifBlank { appName },
                "New message · Content hidden"
            )
            NotificationPrivacyMode.HIDE_CONTENT -> Pair(
                appName,
                "Notification received"
            )
        }

        val iconBitmap = runCatching {
            val drawable = packageManager.getApplicationIcon(sbn.packageName)
            BitmapUtils.drawableToSafeBitmap(drawable, 72)
        }.getOrNull()

        pendingIntents.remove(sbn.key)
        notif.contentIntent?.let { pendingIntents[sbn.key] = it }

        app.orchestrator.postEvent(
            IslandEvent.NotificationAlert(
                notificationKey = sbn.key,
                packageName = sbn.packageName,
                appName = appName,
                category = category,
                title = finalTitle,
                message = finalMessage,
                appIcon = iconBitmap,
                canOpenApp = notif.contentIntent != null
            )
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        pendingIntents.remove(sbn.key)
    }

    private fun resolveAppLabel(pkg: String): String {
        return try {
            val info = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            pkg.substringAfterLast('.')
        }
    }

    private fun classifyPackage(pkg: String): NotificationCategory {
        val defaultSms = runCatching { Telephony.Sms.getDefaultSmsPackage(this) }.getOrNull()
        return when {
            pkg == "com.whatsapp" || pkg == "com.whatsapp.w4b" -> NotificationCategory.WHATSAPP
            pkg == "com.instagram.android" -> NotificationCategory.INSTAGRAM
            pkg == defaultSms ||
                pkg == "com.google.android.apps.messaging" ||
                pkg == "com.samsung.android.messaging" ||
                pkg == "com.android.mms" -> NotificationCategory.SMS
            else -> NotificationCategory.OTHER
        }
    }
}
