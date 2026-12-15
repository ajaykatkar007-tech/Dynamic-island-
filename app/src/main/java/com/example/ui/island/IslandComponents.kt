package com.example.ui.island

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.BatteryAlertType
import com.example.domain.model.CallStatus
import com.example.domain.model.IslandEvent
import com.example.domain.model.NotificationCategory
import com.example.domain.model.TimerMode
import com.example.domain.model.VolumeStreamType
import com.example.ui.theme.AmberCharge
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAudio
import com.example.utils.TimeFormatters

@Composable
fun AnimatedEqualizerBars(
    isPlaying: Boolean,
    tint: Color = VioletAudio,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "eq_transition")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_bar1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(340, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_bar2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_bar3"
    )
    val bar4 by transition.animateFloat(
        initialValue = 0.75f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(390, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_bar4"
    )

    val levels = if (isPlaying) listOf(bar1, bar2, bar3, bar4) else listOf(0.22f, 0.22f, 0.22f, 0.22f)
    Row(
        modifier = modifier.height(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        levels.forEach { frac ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((14f * frac).dp.coerceAtLeast(3.dp))
                    .clip(RoundedCornerShape(50))
                    .background(tint)
            )
        }
    }
}

@Composable
fun CircularRingIndicator(
    progress: Float,
    color: Color,
    trackColor: Color = Color.White.copy(alpha = 0.14f),
    strokeWidth: Dp = 2.5.dp,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(250),
        label = "ring_progress"
    )
    Canvas(modifier = modifier) {
        val strokePx = strokeWidth.toPx()
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        val topLeft = Offset(strokePx / 2f, strokePx / 2f)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * animatedProgress,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun CompactEventPillContent(
    event: IslandEvent,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when (event) {
            is IslandEvent.PhoneCall -> {
                val accent = if (event.status == CallStatus.ENDED) CoralAlert else EmeraldPulse
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = event.callerName,
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(72.dp)
                    )
                }
                Text(
                    text = when (event.status) {
                        CallStatus.INCOMING -> "Ring"
                        CallStatus.ENDED -> "Ended"
                        CallStatus.ACTIVE -> TimeFormatters.formatCallSeconds(event.elapsedSeconds)
                    },
                    color = accent,
                    fontFamily = MonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            is IslandEvent.MusicPlayback -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (event.albumArt != null) {
                        Image(
                            bitmap = event.albumArt.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(VioletAudio.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = VioletAudio,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = event.trackTitle,
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                AnimatedEqualizerBars(isPlaying = event.isPlaying, tint = VioletAudio)
            }

            is IslandEvent.TimerStopwatch -> {
                val accent = if (event.isFinished) CoralAlert else AmberCharge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(20.dp)) {
                        CircularRingIndicator(
                            progress = event.progress,
                            color = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Text(
                        text = if (event.mode == TimerMode.COUNTDOWN) "Timer" else "Watch",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Text(
                    text = if (event.isFinished) "Done!" else TimeFormatters.formatDurationMs(event.currentMs),
                    color = accent,
                    fontFamily = MonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            is IslandEvent.NotificationAlert -> {
                val badgeTint = categoryColor(event.category)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    NotificationIconBadge(event = event, size = 22.dp)
                    Text(
                        text = event.title,
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = event.appName,
                    color = badgeTint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            is IslandEvent.BatteryStatus -> {
                val accent = when (event.alertType) {
                    BatteryAlertType.LOW_BATTERY -> CoralAlert
                    BatteryAlertType.CHARGING_DISCONNECTED -> AmberCharge
                    else -> EmeraldPulse
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = batteryIconFor(event),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when (event.alertType) {
                            BatteryAlertType.CHARGING_CONNECTED -> "Charging"
                            BatteryAlertType.CHARGING_DISCONNECTED -> "Unplugged"
                            BatteryAlertType.FULLY_CHARGED -> "Full"
                            BatteryAlertType.LOW_BATTERY -> "Low"
                            BatteryAlertType.AMBIENT -> "Battery"
                        },
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Text(
                    text = "${event.level}%",
                    color = accent,
                    fontFamily = MonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            is IslandEvent.BluetoothStatus -> {
                val accent = if (event.isConnected) ElectricCyan else TextSecondary
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (event.isConnected) Icons.Rounded.Headphones else Icons.Rounded.BluetoothDisabled,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = event.deviceName,
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (event.isConnected) "Paired" else "Off",
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            is IslandEvent.VolumeStatus -> {
                val accent = if (event.isMuted) CoralAlert else ElectricCyan
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (event.isMuted) Icons.AutoMirrored.Rounded.VolumeMute else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    LinearProgressIndicator(
                        progress = { event.fraction },
                        color = accent,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = "${(event.fraction * 100).toInt()}%",
                        color = TextPrimary,
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SecondarySplitBadge(
    event: IslandEvent,
    containerColor: Color,
    borderColor: Color,
    sizeDp: Dp = 36.dp
) {
    Box(
        modifier = Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when (event) {
            is IslandEvent.TimerStopwatch -> {
                val accent = if (event.isFinished) CoralAlert else AmberCharge
                CircularRingIndicator(
                    progress = event.progress,
                    color = accent,
                    modifier = Modifier.size(sizeDp - 8.dp)
                )
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp)
                )
            }
            is IslandEvent.MusicPlayback -> {
                if (event.albumArt != null) {
                    Image(
                        bitmap = event.albumArt.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(sizeDp - 8.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = VioletAudio,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            is IslandEvent.PhoneCall -> {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    tint = EmeraldPulse,
                    modifier = Modifier.size(16.dp)
                )
            }
            is IslandEvent.BatteryStatus -> {
                Icon(
                    imageVector = batteryIconFor(event),
                    contentDescription = null,
                    tint = EmeraldPulse,
                    modifier = Modifier.size(16.dp)
                )
            }
            is IslandEvent.BluetoothStatus -> {
                Icon(
                    imageVector = Icons.Rounded.BluetoothConnected,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(16.dp)
                )
            }
            is IslandEvent.NotificationAlert -> {
                NotificationIconBadge(event = event, size = sizeDp - 10.dp)
            }
            is IslandEvent.VolumeStatus -> {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ExpandedEventCardContent(
    event: IslandEvent,
    callbacks: IslandCallbacks,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        when (event) {
            is IslandEvent.MusicPlayback -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (event.albumArt != null) {
                        Image(
                            bitmap = event.albumArt.asImageBitmap(),
                            contentDescription = event.trackTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(VioletAudio.copy(alpha = 0.45f), ElectricCyan.copy(alpha = 0.35f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.trackTitle,
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${event.artist}${if (event.appName.isNotBlank()) " · ${event.appName}" else ""}",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    AnimatedEqualizerBars(isPlaying = event.isPlaying, tint = VioletAudio)
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { event.progress },
                    color = VioletAudio,
                    trackColor = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = TimeFormatters.formatDurationMs(event.positionMs),
                        color = TextSecondary,
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp
                    )
                    Text(
                        text = TimeFormatters.formatDurationMs(event.durationMs),
                        color = TextSecondary,
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = callbacks.onSkipPrevious,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("island_music_prev")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_previous_track),
                            tint = TextPrimary
                        )
                    }
                    FilledTonalIconButton(
                        onClick = callbacks.onTogglePlayPause,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("island_music_play_pause")
                    ) {
                        Icon(
                            imageVector = if (event.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause)
                        )
                    }
                    IconButton(
                        onClick = callbacks.onSkipNext,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("island_music_next")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.cd_next_track),
                            tint = TextPrimary
                        )
                    }
                    IconButton(
                        onClick = callbacks.onCollapse,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = stringResource(R.string.cd_collapse_island),
                            tint = TextSecondary
                        )
                    }
                }
            }

            is IslandEvent.PhoneCall -> {
                val accent = if (event.status == CallStatus.ENDED) CoralAlert else EmeraldPulse
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (event.status) {
                                CallStatus.INCOMING -> "Incoming Call"
                                CallStatus.ACTIVE -> "Active Call · ${TimeFormatters.formatCallSeconds(event.elapsedSeconds)}"
                                CallStatus.ENDED -> "Call Ended"
                            },
                            color = accent,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = event.callerName,
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (event.phoneNumber.isNotBlank() && event.phoneNumber != event.callerName) {
                            Text(
                                text = event.phoneNumber,
                                color = TextSecondary,
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp
                            )
                        }
                    }
                    IconButton(onClick = callbacks.onCollapse, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = stringResource(R.string.cd_collapse_island),
                            tint = TextSecondary
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = callbacks.onToggleCallMute,
                        shape = RoundedCornerShape(50),
                        color = if (event.isMuted) CoralAlert.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("island_call_mute")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (event.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = if (event.isMuted) CoralAlert else TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (event.isMuted) "Muted" else "Mute",
                                color = TextPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    Surface(
                        onClick = callbacks.onToggleCallSpeaker,
                        shape = RoundedCornerShape(50),
                        color = if (event.isSpeaker) ElectricCyan.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("island_call_speaker")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = if (event.isSpeaker) ElectricCyan else TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Speaker",
                                color = TextPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            is IslandEvent.TimerStopwatch -> {
                val accent = if (event.isFinished) CoralAlert else AmberCharge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
                        CircularRingIndicator(
                            progress = event.progress,
                            color = accent,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(52.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.label,
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = if (event.isFinished) "Time's Up" else TimeFormatters.formatDurationMs(event.currentMs),
                            color = accent,
                            fontFamily = MonoFontFamily,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    FilledTonalIconButton(
                        onClick = callbacks.onToggleTimerPause,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = accent.copy(alpha = 0.22f),
                            contentColor = accent
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("island_timer_pause")
                    ) {
                        Icon(
                            imageVector = if (event.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    FilledTonalIconButton(
                        onClick = callbacks.onStopTimer,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = CoralAlert.copy(alpha = 0.2f),
                            contentColor = CoralAlert
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("island_timer_stop")
                    ) {
                        Icon(imageVector = Icons.Rounded.Stop, contentDescription = null)
                    }
                }
            }

            is IslandEvent.NotificationAlert -> {
                val accent = categoryColor(event.category)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    NotificationIconBadge(event = event, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.appName,
                            color = accent,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = event.title,
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { callbacks.onDismissNotification(event) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("island_notif_dismiss")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss notification",
                            tint = TextSecondary
                        )
                    }
                }
                if (event.message.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = event.message,
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { callbacks.onOpenNotification(event) },
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.22f),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("island_notif_open")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Open ${event.appName}",
                                color = accent,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            is IslandEvent.BatteryStatus -> {
                val accent = when (event.alertType) {
                    BatteryAlertType.LOW_BATTERY -> CoralAlert
                    BatteryAlertType.CHARGING_DISCONNECTED -> AmberCharge
                    else -> EmeraldPulse
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
                        CircularRingIndicator(
                            progress = event.level / 100f,
                            color = accent,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(52.dp)
                        )
                        Icon(
                            imageVector = batteryIconFor(event),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (event.alertType) {
                                BatteryAlertType.CHARGING_CONNECTED -> "Charging Connected"
                                BatteryAlertType.CHARGING_DISCONNECTED -> "Power Disconnected"
                                BatteryAlertType.FULLY_CHARGED -> "Battery Fully Charged"
                                BatteryAlertType.LOW_BATTERY -> "Low Battery Warning"
                                BatteryAlertType.AMBIENT -> if (event.isCharging) "Charging" else "Battery Status"
                            },
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${event.level}% · ${event.temperatureC}°C",
                            color = accent,
                            fontFamily = MonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = callbacks.onCollapse, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = stringResource(R.string.cd_collapse_island),
                            tint = TextSecondary
                        )
                    }
                }
            }

            is IslandEvent.BluetoothStatus -> {
                val accent = if (event.isConnected) ElectricCyan else TextSecondary
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (event.isConnected) Icons.Rounded.Headphones else Icons.Rounded.Bluetooth,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (event.isConnected) "${event.deviceTypeLabel} Connected" else "Bluetooth Disconnected",
                            color = accent,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = event.deviceName,
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    event.batteryPercent?.let { pct ->
                        Text(
                            text = "$pct%",
                            color = EmeraldPulse,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            is IslandEvent.VolumeStatus -> {
                val accent = if (event.isMuted) CoralAlert else ElectricCyan
                val streamTitle = when (event.streamType) {
                    VolumeStreamType.MEDIA -> "Media Volume"
                    VolumeStreamType.RING -> "Ringtone Volume"
                    VolumeStreamType.CALL -> "Call Volume"
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (event.isMuted) Icons.AutoMirrored.Rounded.VolumeMute else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = streamTitle,
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (event.isMuted) "Muted" else "${(event.fraction * 100).toInt()}%",
                                color = accent,
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { event.fraction },
                            color = accent,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationIconBadge(
    event: IslandEvent.NotificationAlert,
    size: Dp
) {
    val accent = categoryColor(event.category)
    if (event.appIcon != null) {
        Image(
            bitmap = event.appIcon.asImageBitmap(),
            contentDescription = event.appName,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = categoryIcon(event.category),
                contentDescription = event.appName,
                tint = accent,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

private fun categoryColor(category: NotificationCategory): Color = when (category) {
    NotificationCategory.WHATSAPP -> EmeraldPulse
    NotificationCategory.SMS -> ElectricCyan
    NotificationCategory.INSTAGRAM -> CoralAlert
    NotificationCategory.OTHER -> VioletAudio
}

private fun categoryIcon(category: NotificationCategory): ImageVector = when (category) {
    NotificationCategory.WHATSAPP -> Icons.Rounded.Forum
    NotificationCategory.SMS -> Icons.Rounded.Sms
    NotificationCategory.INSTAGRAM -> Icons.Rounded.PhotoCamera
    NotificationCategory.OTHER -> Icons.Rounded.Notifications
}

private fun batteryIconFor(event: IslandEvent.BatteryStatus): ImageVector = when {
    event.alertType == BatteryAlertType.LOW_BATTERY -> Icons.Rounded.BatteryAlert
    event.alertType == BatteryAlertType.FULLY_CHARGED -> Icons.Rounded.BatteryFull
    event.isCharging -> Icons.Rounded.BatteryChargingFull
    else -> Icons.Rounded.BatteryStd
}
