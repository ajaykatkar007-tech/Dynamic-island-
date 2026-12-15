package com.example.data.preferences

import com.example.domain.model.NotificationPrivacyMode
import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationPrivacyModeTest {

    @Test
    fun `unset privacy preference defaults to sender only`() {
        assertEquals(
            NotificationPrivacyMode.SENDER_ONLY,
            notificationPrivacyModeFromPreference(null)
        )
    }

    @Test
    fun `saved full content preference remains full content`() {
        assertEquals(
            NotificationPrivacyMode.FULL_CONTENT,
            notificationPrivacyModeFromPreference(NotificationPrivacyMode.FULL_CONTENT.name)
        )
    }
}
