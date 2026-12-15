package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppThemeMode
import com.example.domain.model.IslandSettings
import com.example.domain.model.IslandThemeMode
import com.example.domain.model.NotificationPrivacyMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.islandDataStore: DataStore<Preferences> by preferencesDataStore(name = "dynamic_pill_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val IS_ENABLED = booleanPreferencesKey("is_enabled")
        val PILL_WIDTH_DP = floatPreferencesKey("pill_width_dp")
        val PILL_HEIGHT_DP = floatPreferencesKey("pill_height_dp")
        val HORIZONTAL_OFFSET_DP = floatPreferencesKey("horizontal_offset_dp")
        val VERTICAL_OFFSET_DP = floatPreferencesKey("vertical_offset_dp")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val ISLAND_THEME = stringPreferencesKey("island_theme")
        val APP_THEME = stringPreferencesKey("app_theme")
        val PRIVACY_MODE = stringPreferencesKey("privacy_mode")
        val FILTER_ALL_NOTIFS = booleanPreferencesKey("filter_all_notifs")
        val ALLOWED_PACKAGES = stringSetPreferencesKey("allowed_packages")
        val BATTERY_ENABLED = booleanPreferencesKey("battery_enabled")
        val LOW_BATTERY_THRESHOLD = intPreferencesKey("low_battery_threshold")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val CALLS_ENABLED = booleanPreferencesKey("calls_enabled")
        val BLUETOOTH_ENABLED = booleanPreferencesKey("bluetooth_enabled")
        val VOLUME_ENABLED = booleanPreferencesKey("volume_enabled")
        val TIMER_ENABLED = booleanPreferencesKey("timer_enabled")
        val START_ON_BOOT = booleanPreferencesKey("start_on_boot")
    }

    val settingsFlow: Flow<IslandSettings> = context.islandDataStore.data.map { prefs ->
        IslandSettings(
            isEnabled = prefs[Keys.IS_ENABLED] ?: false,
            pillWidthDp = prefs[Keys.PILL_WIDTH_DP] ?: 128f,
            pillHeightDp = prefs[Keys.PILL_HEIGHT_DP] ?: 36f,
            horizontalOffsetDp = prefs[Keys.HORIZONTAL_OFFSET_DP] ?: 0f,
            verticalOffsetDp = prefs[Keys.VERTICAL_OFFSET_DP] ?: 10f,
            animationSpeed = prefs[Keys.ANIMATION_SPEED] ?: 1.0f,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            islandTheme = prefs[Keys.ISLAND_THEME]
                ?.let { runCatching { IslandThemeMode.valueOf(it) }.getOrNull() }
                ?: IslandThemeMode.AMOLED_BLACK,
            appTheme = prefs[Keys.APP_THEME]
                ?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                ?: AppThemeMode.DARK,
            privacyMode = notificationPrivacyModeFromPreference(prefs[Keys.PRIVACY_MODE]),
            filterAllNotifications = prefs[Keys.FILTER_ALL_NOTIFS] ?: false,
            allowedPackages = prefs[Keys.ALLOWED_PACKAGES] ?: IslandSettings.DEFAULT_ALLOWED_PACKAGES,
            batteryModuleEnabled = prefs[Keys.BATTERY_ENABLED] ?: true,
            lowBatteryThreshold = prefs[Keys.LOW_BATTERY_THRESHOLD] ?: 20,
            musicModuleEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            notificationsModuleEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            callsModuleEnabled = prefs[Keys.CALLS_ENABLED] ?: true,
            bluetoothModuleEnabled = prefs[Keys.BLUETOOTH_ENABLED] ?: true,
            volumeModuleEnabled = prefs[Keys.VOLUME_ENABLED] ?: true,
            timerModuleEnabled = prefs[Keys.TIMER_ENABLED] ?: true,
            startOnBoot = prefs[Keys.START_ON_BOOT] ?: false
        )
    }

    suspend fun update(transform: (IslandSettings) -> IslandSettings) {
        context.islandDataStore.edit { prefs ->
            val current = IslandSettings(
                isEnabled = prefs[Keys.IS_ENABLED] ?: false,
                pillWidthDp = prefs[Keys.PILL_WIDTH_DP] ?: 128f,
                pillHeightDp = prefs[Keys.PILL_HEIGHT_DP] ?: 36f,
                horizontalOffsetDp = prefs[Keys.HORIZONTAL_OFFSET_DP] ?: 0f,
                verticalOffsetDp = prefs[Keys.VERTICAL_OFFSET_DP] ?: 10f,
                animationSpeed = prefs[Keys.ANIMATION_SPEED] ?: 1.0f,
                hapticFeedbackEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
                islandTheme = prefs[Keys.ISLAND_THEME]
                    ?.let { runCatching { IslandThemeMode.valueOf(it) }.getOrNull() }
                    ?: IslandThemeMode.AMOLED_BLACK,
                appTheme = prefs[Keys.APP_THEME]
                    ?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                    ?: AppThemeMode.DARK,
                privacyMode = notificationPrivacyModeFromPreference(prefs[Keys.PRIVACY_MODE]),
                filterAllNotifications = prefs[Keys.FILTER_ALL_NOTIFS] ?: false,
                allowedPackages = prefs[Keys.ALLOWED_PACKAGES] ?: IslandSettings.DEFAULT_ALLOWED_PACKAGES,
                batteryModuleEnabled = prefs[Keys.BATTERY_ENABLED] ?: true,
                lowBatteryThreshold = prefs[Keys.LOW_BATTERY_THRESHOLD] ?: 20,
                musicModuleEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
                notificationsModuleEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                callsModuleEnabled = prefs[Keys.CALLS_ENABLED] ?: true,
                bluetoothModuleEnabled = prefs[Keys.BLUETOOTH_ENABLED] ?: true,
                volumeModuleEnabled = prefs[Keys.VOLUME_ENABLED] ?: true,
                timerModuleEnabled = prefs[Keys.TIMER_ENABLED] ?: true,
                startOnBoot = prefs[Keys.START_ON_BOOT] ?: false
            )
            val next = transform(current)
            prefs[Keys.IS_ENABLED] = next.isEnabled
            prefs[Keys.PILL_WIDTH_DP] = next.pillWidthDp
            prefs[Keys.PILL_HEIGHT_DP] = next.pillHeightDp
            prefs[Keys.HORIZONTAL_OFFSET_DP] = next.horizontalOffsetDp
            prefs[Keys.VERTICAL_OFFSET_DP] = next.verticalOffsetDp
            prefs[Keys.ANIMATION_SPEED] = next.animationSpeed
            prefs[Keys.HAPTIC_ENABLED] = next.hapticFeedbackEnabled
            prefs[Keys.ISLAND_THEME] = next.islandTheme.name
            prefs[Keys.APP_THEME] = next.appTheme.name
            prefs[Keys.PRIVACY_MODE] = next.privacyMode.name
            prefs[Keys.FILTER_ALL_NOTIFS] = next.filterAllNotifications
            prefs[Keys.ALLOWED_PACKAGES] = next.allowedPackages
            prefs[Keys.BATTERY_ENABLED] = next.batteryModuleEnabled
            prefs[Keys.LOW_BATTERY_THRESHOLD] = next.lowBatteryThreshold
            prefs[Keys.MUSIC_ENABLED] = next.musicModuleEnabled
            prefs[Keys.NOTIFICATIONS_ENABLED] = next.notificationsModuleEnabled
            prefs[Keys.CALLS_ENABLED] = next.callsModuleEnabled
            prefs[Keys.BLUETOOTH_ENABLED] = next.bluetoothModuleEnabled
            prefs[Keys.VOLUME_ENABLED] = next.volumeModuleEnabled
            prefs[Keys.TIMER_ENABLED] = next.timerModuleEnabled
            prefs[Keys.START_ON_BOOT] = next.startOnBoot
        }
    }
}


internal fun notificationPrivacyModeFromPreference(value: String?): NotificationPrivacyMode =
    value?.let { runCatching { NotificationPrivacyMode.valueOf(it) }.getOrNull() }
        ?: NotificationPrivacyMode.SENDER_ONLY
