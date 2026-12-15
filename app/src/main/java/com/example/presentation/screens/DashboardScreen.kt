package com.example.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.timer.TimerUiState
import com.example.domain.model.IslandSettings
import com.example.domain.model.IslandSnapshot
import com.example.permissions.PermissionSummary
import com.example.receivers.BatteryTelemetry
import com.example.ui.island.DynamicIslandHost
import com.example.ui.island.IslandCallbacks
import com.example.ui.theme.AmberCharge
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.utils.TimeFormatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    settings: IslandSettings,
    snapshot: IslandSnapshot,
    timerState: TimerUiState,
    permissions: PermissionSummary,
    isOverlayRunning: Boolean,
    batteryTelemetry: BatteryTelemetry,
    islandCallbacks: IslandCallbacks,
    onToggleOverlay: (Boolean) -> Unit,
    onGrantOverlay: () -> Unit,
    onGrantNotificationListener: () -> Unit,
    onGrantPostNotifications: () -> Unit,
    onGrantBluetooth: () -> Unit,
    onGrantPhoneState: () -> Unit,
    onTriggerBattery: () -> Unit,
    onTriggerMusic: () -> Unit,
    onTriggerNotification: () -> Unit,
    onTriggerCall: () -> Unit,
    onTriggerBluetooth: () -> Unit,
    onTriggerVolume: () -> Unit,
    onClearIsland: () -> Unit,
    onStartCountdown: (Int) -> Unit,
    onStartStopwatch: () -> Unit,
    onToggleTimerPause: () -> Unit,
    onStopTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            LiveIslandStageCard(
                settings = settings,
                snapshot = snapshot,
                isOverlayRunning = isOverlayRunning,
                batteryTelemetry = batteryTelemetry,
                islandCallbacks = islandCallbacks,
                onToggleOverlay = onToggleOverlay,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline,
                            MaterialTheme.shapes.large
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Interactive Island Stage",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Tap any module to preview live transitions; tap pill to expand",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ModuleTriggerChip("Music", Icons.Rounded.MusicNote, onTriggerMusic, "trigger_music")
                            ModuleTriggerChip("WhatsApp", Icons.Rounded.Forum, onTriggerNotification, "trigger_notif")
                            ModuleTriggerChip("Battery", Icons.Rounded.BatteryChargingFull, onTriggerBattery, "trigger_battery")
                            ModuleTriggerChip("Call", Icons.Rounded.Call, onTriggerCall, "trigger_call")
                            ModuleTriggerChip("Bluetooth", Icons.Rounded.Bluetooth, onTriggerBluetooth, "trigger_bt")
                            ModuleTriggerChip("Volume", Icons.AutoMirrored.Rounded.VolumeUp, onTriggerVolume, "trigger_vol")
                            ModuleTriggerChip("Clear", Icons.Rounded.Close, onClearIsland, "trigger_clear")
                        }
                    }
                }
            }

            item {
                TimerQuickCard(
                    timerState = timerState,
                    onStartCountdown = onStartCountdown,
                    onStartStopwatch = onStartStopwatch,
                    onToggleTimerPause = onToggleTimerPause,
                    onStopTimer = onStopTimer
                )
            }

            item {
                PermissionsChecklistCard(
                    permissions = permissions,
                    onGrantOverlay = onGrantOverlay,
                    onGrantNotificationListener = onGrantNotificationListener,
                    onGrantPostNotifications = onGrantPostNotifications,
                    onGrantBluetooth = onGrantBluetooth,
                    onGrantPhoneState = onGrantPhoneState
                )
            }

            item {
                Spacer(Modifier.height(16.dp))
            }
        }
        }
    }
}

@Composable
private fun LiveIslandStageCard(
    settings: IslandSettings,
    snapshot: IslandSnapshot,
    isOverlayRunning: Boolean,
    batteryTelemetry: BatteryTelemetry,
    islandCallbacks: IslandCallbacks,
    onToggleOverlay: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = ObsidianBlack),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline,
                MaterialTheme.shapes.extraLarge
            )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_island_hero_1797281768703),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                alpha = 0.42f,
                modifier = Modifier
                    .fillMaxWidth()
                    .matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.45f),
                                Color(0xFF06080D).copy(alpha = 0.92f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (isOverlayRunning) EmeraldPulse.copy(alpha = 0.16f) else ElectricCyan.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isOverlayRunning) EmeraldPulse else ElectricCyan)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (isOverlayRunning) R.string.island_status_active else R.string.island_status_standby
                                ),
                                color = if (isOverlayRunning) EmeraldPulse else ElectricCyan,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Text(
                        text = "${batteryTelemetry.level}%${if (batteryTelemetry.isCharging) " ⚡" else ""}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Spacer(Modifier.height(10.dp))

                val stageHeight by androidx.compose.animation.core.animateDpAsState(
                    targetValue = if (snapshot.expansionState == com.example.domain.model.IslandExpansionState.EXPANDED) {
                        192.dp
                    } else {
                        68.dp
                    },
                    label = "stage_height"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(stageHeight)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.Black.copy(alpha = 0.48f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                        .padding(top = 12.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    DynamicIslandHost(
                        snapshot = snapshot,
                        settings = settings,
                        callbacks = islandCallbacks,
                        applyOffsets = false
                    )
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "System-Wide Overlay",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = if (isOverlayRunning) {
                                "Floating above apps and home screen"
                            } else {
                                "Turn on to render above all apps"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.68f)
                        )
                    }
                    Switch(
                        checked = settings.isEnabled,
                        onCheckedChange = onToggleOverlay,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = EmeraldPulse
                        ),
                        modifier = Modifier.testTag("master_overlay_switch")
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleTriggerChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String
) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            labelColor = MaterialTheme.colorScheme.onSurface,
            leadingIconContentColor = ElectricCyan
        ),
        modifier = Modifier.testTag(tag)
    )
}

@Composable
private fun TimerQuickCard(
    timerState: TimerUiState,
    onStartCountdown: (Int) -> Unit,
    onStartStopwatch: () -> Unit,
    onToggleTimerPause: () -> Unit,
    onStopTimer: () -> Unit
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = AmberCharge,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Timer & Stopwatch",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (timerState.isActive) {
                    Text(
                        text = if (timerState.isFinished) "Done!" else TimeFormatters.formatDurationMs(timerState.currentMs),
                        color = if (timerState.isFinished) CoralAlert else AmberCharge,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (!timerState.isActive) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onStartCountdown(1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_timer_1m")
                    ) { Text("1m") }
                    FilledTonalButton(
                        onClick = { onStartCountdown(5) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_timer_5m")
                    ) { Text("5m") }
                    FilledTonalButton(
                        onClick = { onStartCountdown(10) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_timer_10m")
                    ) { Text("10m") }
                    OutlinedButton(
                        onClick = onStartStopwatch,
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("start_stopwatch")
                    ) { Text("Watch") }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleTimerPause,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberCharge, contentColor = ObsidianBlack),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_timer_toggle")
                    ) {
                        Icon(
                            imageVector = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (timerState.isRunning) "Pause" else "Resume")
                    }
                    OutlinedButton(
                        onClick = onStopTimer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_timer_stop")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = null,
                            tint = CoralAlert,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Reset")
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionsChecklistCard(
    permissions: PermissionSummary,
    onGrantOverlay: () -> Unit,
    onGrantNotificationListener: () -> Unit,
    onGrantPostNotifications: () -> Unit,
    onGrantBluetooth: () -> Unit,
    onGrantPhoneState: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "System Permissions",
                style = MaterialTheme.typography.titleMedium
            )
            PermissionRow(
                icon = Icons.Rounded.Layers,
                title = stringResource(R.string.permission_overlay_title),
                subtitle = stringResource(R.string.permission_overlay_desc),
                granted = permissions.overlayGranted,
                onGrant = onGrantOverlay,
                tag = "grant_overlay_btn"
            )
            PermissionRow(
                icon = Icons.Rounded.NotificationsActive,
                title = stringResource(R.string.permission_listener_title),
                subtitle = stringResource(R.string.permission_listener_desc),
                granted = permissions.notificationListenerGranted,
                onGrant = onGrantNotificationListener,
                tag = "grant_listener_btn"
            )
            PermissionRow(
                icon = Icons.Rounded.NotificationsActive,
                title = stringResource(R.string.permission_post_notif_title),
                subtitle = stringResource(R.string.permission_post_notif_desc),
                granted = permissions.postNotificationsGranted,
                onGrant = onGrantPostNotifications,
                tag = "grant_post_notif_btn"
            )
            PermissionRow(
                icon = Icons.Rounded.Bluetooth,
                title = stringResource(R.string.permission_bluetooth_title),
                subtitle = stringResource(R.string.permission_bluetooth_desc),
                granted = permissions.bluetoothGranted,
                onGrant = onGrantBluetooth,
                tag = "grant_bt_btn"
            )
            PermissionRow(
                icon = Icons.Rounded.PhoneInTalk,
                title = stringResource(R.string.permission_phone_title),
                subtitle = stringResource(R.string.permission_phone_desc),
                granted = permissions.phoneStateGranted,
                onGrant = onGrantPhoneState,
                tag = "grant_phone_btn"
            )
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    onGrant: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (granted) EmeraldPulse.copy(alpha = 0.16f)
                    else ElectricCyan.copy(alpha = 0.14f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (granted) Icons.Rounded.CheckCircle else icon,
                contentDescription = null,
                tint = if (granted) EmeraldPulse else ElectricCyan,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        if (granted) {
            Surface(
                color = EmeraldPulse.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "Ready",
                    color = EmeraldPulse,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        } else {
            FilledTonalButton(
                onClick = onGrant,
                modifier = Modifier.testTag(tag)
            ) {
                Text("Grant")
            }
        }
    }
}
