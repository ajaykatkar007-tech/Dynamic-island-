package com.example.services

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.MainActivity
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NotificationPendingIntentStoreTest {

    @Test
    fun `notification update without content intent removes previous pending intent`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val oldIntent = PendingIntent.getActivity(
            context,
            7001,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val store = NotificationPendingIntentStore()

        store.update("notification-key", oldIntent)
        assertNotNull(store["notification-key"])

        store.update("notification-key", null)

        assertNull(store["notification-key"])
    }
}
