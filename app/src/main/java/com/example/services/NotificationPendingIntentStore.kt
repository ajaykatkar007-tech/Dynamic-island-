package com.example.services

import android.app.PendingIntent
import java.util.concurrent.ConcurrentHashMap

/**
 * Keeps the launch action associated with each active notification.
 * A notification update with no content intent must clear an older action.
 */
internal class NotificationPendingIntentStore {
    private val intents = ConcurrentHashMap<String, PendingIntent>()

    operator fun get(key: String): PendingIntent? = intents[key]

    fun update(key: String, contentIntent: PendingIntent?) {
        intents.remove(key)
        contentIntent?.let { intents[key] = it }
    }

    fun remove(key: String) {
        intents.remove(key)
    }

    fun clear() {
        intents.clear()
    }
}
