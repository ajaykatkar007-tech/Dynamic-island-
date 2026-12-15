package com.example.domain.model

enum class IslandThemeMode(val displayName: String) {
    AMOLED_BLACK("AMOLED Black"),
    ADAPTIVE_DARK("Obsidian Glass"),
    FROSTED_CARBON("Carbon Edge")
}

enum class NotificationPrivacyMode(val displayName: String, val description: String) {
    FULL_CONTENT("Full Preview", "Show sender name and message text"),
    SENDER_ONLY("Sender Only", "Show app and sender, hide message body"),
    HIDE_CONTENT("Private", "Show app icon and generic alert only")
}

enum class AppThemeMode(val displayName: String) {
    DARK("AMOLED Dark"),
    LIGHT("Daylight"),
    SYSTEM("System")
}

data class IslandSettings(
    val isEnabled: Boolean = false,
    val pillWidthDp: Float = 128f,
    val pillHeightDp: Float = 36f,
    val horizontalOffsetDp: Float = 0f,
    val verticalOffsetDp: Float = 10f,
    val animationSpeed: Float = 1.0f,
    val hapticFeedbackEnabled: Boolean = true,
    val islandTheme: IslandThemeMode = IslandThemeMode.AMOLED_BLACK,
    val appTheme: AppThemeMode = AppThemeMode.DARK,
    val privacyMode: NotificationPrivacyMode = NotificationPrivacyMode.FULL_CONTENT,
    val filterAllNotifications: Boolean = false,
    val allowedPackages: Set<String> = DEFAULT_ALLOWED_PACKAGES,
    val batteryModuleEnabled: Boolean = true,
    val lowBatteryThreshold: Int = 20,
    val musicModuleEnabled: Boolean = true,
    val notificationsModuleEnabled: Boolean = true,
    val callsModuleEnabled: Boolean = true,
    val bluetoothModuleEnabled: Boolean = true,
    val volumeModuleEnabled: Boolean = true,
    val timerModuleEnabled: Boolean = true,
    val startOnBoot: Boolean = false
) {
    fun isSlotEnabled(slot: EventSlot): Boolean = when (slot) {
        EventSlot.BATTERY -> batteryModuleEnabled
        EventSlot.MUSIC -> musicModuleEnabled
        EventSlot.NOTIFICATION -> notificationsModuleEnabled
        EventSlot.CALL -> callsModuleEnabled
        EventSlot.BLUETOOTH -> bluetoothModuleEnabled
        EventSlot.VOLUME -> volumeModuleEnabled
        EventSlot.TIMER -> timerModuleEnabled
    }

    companion object {
        val DEFAULT_ALLOWED_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "com.instagram.android",
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging",
            "org.telegram.messenger",
            "com.google.android.gm"
        )
    }
}
