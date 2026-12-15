package com.example.presentation.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.apps.AppFilterItem
import com.example.domain.model.IslandSettings
import com.example.domain.model.NotificationPrivacyMode
import com.example.receivers.BatteryTelemetry
import com.example.ui.theme.AmberCharge
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.VioletAudio
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ModulesScreen(
    settings: IslandSettings,
    batteryTelemetry: BatteryTelemetry,
    selectableApps: List<AppFilterItem>,
    onUpdateSettings: ((IslandSettings) -> IslandSettings) -> Unit,
    onTogglePackageAllowed: (String) -> Unit,
    onSelectPrivacyMode: (NotificationPrivacyMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAppPickerSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Modules & Privacy",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Control each live integration and choose how private content appears.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Battery Module
            item {
                ModuleSectionCard(
                    icon = Icons.Rounded.BatteryChargingFull,
                    tint = EmeraldPulse,
                    title = "Battery Alerts",
                    subtitle = "Live level ${batteryTelemetry.level}% · ${if (batteryTelemetry.isCharging) "Charging" else "On battery"}",
                    checked = settings.batteryModuleEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(batteryModuleEnabled = enabled) }
                    },
                    tag = "module_battery_switch"
                ) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Low Battery Warning Threshold",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${settings.lowBatteryThreshold}%",
                            color = AmberCharge,
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Slider(
                        value = settings.lowBatteryThreshold.toFloat(),
                        onValueChange = { value ->
                            onUpdateSettings { it.copy(lowBatteryThreshold = value.roundToInt()) }
                        },
                        valueRange = 10f..35f,
                        steps = 4,
                        enabled = settings.batteryModuleEnabled
                    )
                }
            }

            // Music Module
            item {
                ModuleSectionCard(
                    icon = Icons.Rounded.MusicNote,
                    tint = VioletAudio,
                    title = "Media & Music Player",
                    subtitle = "Syncs album art, waveform, and controls via Android MediaSession",
                    checked = settings.musicModuleEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(musicModuleEnabled = enabled) }
                    },
                    tag = "module_music_switch"
                )
            }

            // Notifications Module + Privacy + App Filter
            item {
                ModuleSectionCard(
                    icon = Icons.Rounded.Notifications,
                    tint = ElectricCyan,
                    title = "Smart Notifications",
                    subtitle = "WhatsApp, Instagram, SMS, and selected apps",
                    checked = settings.notificationsModuleEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(notificationsModuleEnabled = enabled) }
                    },
                    tag = "module_notif_switch"
                ) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Privacy Mode",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NotificationPrivacyMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.privacyMode == mode,
                                onClick = { onSelectPrivacyMode(mode) },
                                label = { Text(mode.displayName) },
                                modifier = Modifier.testTag("privacy_${mode.name.lowercase()}")
                            )
                        }
                    }
                    Text(
                        text = settings.privacyMode.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Selected Apps Only",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (settings.filterAllNotifications) {
                                    "${settings.allowedPackages.size} apps allowed"
                                } else {
                                    "Showing all non-system notifications"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.filterAllNotifications,
                            onCheckedChange = { onlySelected ->
                                onUpdateSettings { it.copy(filterAllNotifications = onlySelected) }
                            }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showAppPickerSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_app_filter_sheet")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Choose Notification Apps (${settings.allowedPackages.size})")
                    }
                }
            }

            // Phone Calls Module
            item {
                ModuleSectionCard(
                    icon = Icons.Rounded.Call,
                    tint = EmeraldPulse,
                    title = "Phone Call Pill",
                    subtitle = "Shows incoming ring status and live call duration using READ_PHONE_STATE",
                    checked = settings.callsModuleEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(callsModuleEnabled = enabled) }
                    },
                    tag = "module_calls_switch"
                )
            }

            // Bluetooth Module
            item {
                ModuleSectionCard(
                    icon = Icons.Rounded.Bluetooth,
                    tint = ElectricCyan,
                    title = "Bluetooth Accessories",
                    subtitle = "Displays headphone and speaker connection events with device names",
                    checked = settings.bluetoothModuleEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(bluetoothModuleEnabled = enabled) }
                    },
                    tag = "module_bt_switch"
                )
            }

            // Volume & Timer Modules
            item {
                ModuleSectionCard(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    tint = ElectricCyan,
                    title = "Volume Indicator",
                    subtitle = "Smooth hardware volume change bar for Media, Ring, and Call streams",
                    checked = settings.volumeModuleEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(volumeModuleEnabled = enabled) }
                    },
                    tag = "module_volume_switch"
                )
            }

            item {
                ModuleSectionCard(
                    icon = Icons.Rounded.Timer,
                    tint = AmberCharge,
                    title = "Timer & Stopwatch",
                    subtitle = "Live countdown progress ring and stopwatch badge in dual-pill mode",
                    checked = settings.timerModuleEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(timerModuleEnabled = enabled) }
                    },
                    tag = "module_timer_switch"
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAppPickerSheet) {
        ModalBottomSheet(onDismissRequest = { showAppPickerSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Allowed Notification Apps",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Select which apps can display inside your Dynamic Pill when filtering is on.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(selectableApps, key = { it.packageName }) { item ->
                        val checked = settings.allowedPackages.contains(item.packageName)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onTogglePackageAllowed(item.packageName) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${item.categoryHint} · ${item.packageName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ModuleSectionCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
    extraContent: @Composable (() -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    modifier = Modifier.testTag(tag)
                )
            }
            extraContent?.invoke()
        }
    }
}
