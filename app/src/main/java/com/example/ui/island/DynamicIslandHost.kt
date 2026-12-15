package com.example.ui.island

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.IslandEvent
import com.example.domain.model.IslandExpansionState
import com.example.domain.model.IslandSettings
import com.example.domain.model.IslandSnapshot
import com.example.domain.model.IslandThemeMode
import com.example.ui.theme.ObsidianBlack

@Immutable
data class IslandCallbacks(
    val onPillTap: () -> Unit = {},
    val onCollapse: () -> Unit = {},
    val onTogglePlayPause: () -> Unit = {},
    val onSkipNext: () -> Unit = {},
    val onSkipPrevious: () -> Unit = {},
    val onToggleTimerPause: () -> Unit = {},
    val onStopTimer: () -> Unit = {},
    val onOpenNotification: (IslandEvent.NotificationAlert) -> Unit = {},
    val onDismissNotification: (IslandEvent.NotificationAlert) -> Unit = {},
    val onToggleCallMute: () -> Unit = {},
    val onToggleCallSpeaker: () -> Unit = {}
)

@Composable
fun DynamicIslandHost(
    snapshot: IslandSnapshot,
    settings: IslandSettings,
    callbacks: IslandCallbacks,
    modifier: Modifier = Modifier,
    applyOffsets: Boolean = true,
    fitWindowWidth: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val speed = settings.animationSpeed.coerceIn(0.5f, 2.0f)
    val springStiffness = Spring.StiffnessMediumLow * speed
    val damping = Spring.DampingRatioMediumBouncy

    val islandSurface by animateColorAsState(
        targetValue = when (settings.islandTheme) {
            IslandThemeMode.AMOLED_BLACK -> ObsidianBlack
            IslandThemeMode.ADAPTIVE_DARK -> Color(0xFF0A0D14)
            IslandThemeMode.FROSTED_CARBON -> Color(0xFF141923)
        },
        label = "island_surface"
    )

    val borderStrokeColor by animateColorAsState(
        targetValue = when {
            snapshot.expansionState == IslandExpansionState.EXPANDED -> Color.White.copy(alpha = 0.14f)
            settings.islandTheme == IslandThemeMode.FROSTED_CARBON -> Color.White.copy(alpha = 0.18f)
            else -> Color.White.copy(alpha = 0.08f)
        },
        label = "island_border"
    )

    BoxWithConstraints(
        modifier = if (fitWindowWidth) modifier else modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        val maxAvailableWidth = (maxWidth - 24.dp).coerceAtMost(380.dp)

        val targetWidth: Dp = when (snapshot.expansionState) {
            IslandExpansionState.IDLE -> settings.pillWidthDp.dp
            IslandExpansionState.COMPACT -> (settings.pillWidthDp + 86f).dp.coerceAtMost(maxAvailableWidth - 46.dp)
            IslandExpansionState.EXPANDED -> maxAvailableWidth
        }

        val targetHeight: Dp = when (snapshot.expansionState) {
            IslandExpansionState.IDLE -> settings.pillHeightDp.dp
            IslandExpansionState.COMPACT -> (settings.pillHeightDp + 2f).coerceAtLeast(38f).dp
            IslandExpansionState.EXPANDED -> expandedHeightFor(snapshot.primaryEvent)
        }

        val targetCorner: Dp = when (snapshot.expansionState) {
            IslandExpansionState.IDLE, IslandExpansionState.COMPACT -> targetHeight / 2f
            IslandExpansionState.EXPANDED -> 30.dp
        }

        val animWidth by animateDpAsState(
            targetValue = targetWidth,
            animationSpec = spring(dampingRatio = damping, stiffness = springStiffness),
            label = "island_width"
        )
        val animHeight by animateDpAsState(
            targetValue = targetHeight,
            animationSpec = spring(dampingRatio = damping, stiffness = springStiffness),
            label = "island_height"
        )
        val animCorner by animateDpAsState(
            targetValue = targetCorner,
            animationSpec = spring(dampingRatio = damping, stiffness = springStiffness),
            label = "island_corner"
        )

        val xOffset = if (applyOffsets) settings.horizontalOffsetDp.dp else 0.dp
        val yOffset = if (applyOffsets) settings.verticalOffsetDp.dp else 0.dp

        Row(
            modifier = Modifier
                .offset(x = xOffset, y = yOffset),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            val shape = RoundedCornerShape(animCorner)
            Box(
                modifier = Modifier
                    .width(animWidth)
                    .height(animHeight)
                    .shadow(
                        elevation = if (snapshot.expansionState == IslandExpansionState.EXPANDED) 18.dp else 8.dp,
                        shape = shape,
                        ambientColor = Color.Black,
                        spotColor = Color.Black
                    )
                    .clip(shape)
                    .background(islandSurface)
                    .border(width = 1.dp, color = borderStrokeColor, shape = shape)
                    .semantics { contentDescription = "Dynamic Pill status overlay" }
                    .testTag("dynamic_island_pill")
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = Color.White.copy(alpha = 0.16f)),
                        onClick = {
                            if (settings.hapticFeedbackEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            callbacks.onPillTap()
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = Pair(snapshot.expansionState, snapshot.primaryEvent),
                    transitionSpec = {
                        (fadeIn(androidx.compose.animation.core.tween(180)) +
                            scaleIn(initialScale = 0.94f)) togetherWith
                            fadeOut(androidx.compose.animation.core.tween(130))
                    },
                    label = "island_content"
                ) { (expansion, primary) ->
                    when {
                        primary == null || expansion == IslandExpansionState.IDLE -> {
                            IdleCameraCutoutAccent()
                        }
                        expansion == IslandExpansionState.COMPACT -> {
                            CompactEventPillContent(event = primary)
                        }
                        else -> {
                            ExpandedEventCardContent(
                                event = primary,
                                callbacks = callbacks
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = snapshot.secondaryEvent != null &&
                    snapshot.expansionState == IslandExpansionState.COMPACT,
                enter = fadeIn() + scaleIn(initialScale = 0.6f),
                exit = fadeOut() + scaleOut(targetScale = 0.6f)
            ) {
                val sec = snapshot.secondaryEvent
                if (sec != null) {
                    Row {
                        Spacer(Modifier.width(8.dp))
                        SecondarySplitBadge(
                            event = sec,
                            containerColor = islandSurface,
                            borderColor = borderStrokeColor,
                            sizeDp = (settings.pillHeightDp + 2f).coerceAtLeast(36f).dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IdleCameraCutoutAccent() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(Color(0xFF0C121E))
                .border(0.75.dp, Color.White.copy(alpha = 0.08f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFF122338))
        )
    }
}

private fun expandedHeightFor(event: IslandEvent?): Dp = when (event) {
    is IslandEvent.MusicPlayback -> 168.dp
    is IslandEvent.NotificationAlert -> 158.dp
    is IslandEvent.PhoneCall -> 146.dp
    is IslandEvent.TimerStopwatch -> 92.dp
    is IslandEvent.BatteryStatus -> 88.dp
    is IslandEvent.BluetoothStatus -> 84.dp
    is IslandEvent.VolumeStatus -> 78.dp
    null -> 36.dp
}
