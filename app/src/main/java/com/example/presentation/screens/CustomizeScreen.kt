package com.example.presentation.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppThemeMode
import com.example.domain.model.IslandSettings
import com.example.domain.model.IslandSnapshot
import com.example.domain.model.IslandThemeMode
import com.example.ui.island.DynamicIslandHost
import com.example.ui.island.IslandCallbacks
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeScreen(
    settings: IslandSettings,
    snapshot: IslandSnapshot,
    islandCallbacks: IslandCallbacks,
    onUpdateSettings: ((IslandSettings) -> IslandSettings) -> Unit,
    onSelectIslandTheme: (IslandThemeMode) -> Unit,
    onSelectAppTheme: (AppThemeMode) -> Unit,
    onResetDimensions: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = "Geometry & Motion",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Fine-tune pill alignment around your camera cutout and animation feel.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Live Alignment Stage
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF05070B))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.TopCenter
                ) {
                    DynamicIslandHost(
                        snapshot = snapshot,
                        settings = settings,
                        callbacks = islandCallbacks,
                        applyOffsets = true
                    )
                }
            }

            // Dimensions & Position
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Size & Position",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(
                                onClick = onResetDimensions,
                                modifier = Modifier.testTag("reset_dimensions_btn")
                            ) {
                                Text("Reset")
                            }
                        }

                        LabeledSlider(
                            label = "Idle Pill Width",
                            valueDisplay = "${settings.pillWidthDp.roundToInt()} dp",
                            value = settings.pillWidthDp,
                            range = 96f..180f,
                            onValueChange = { w -> onUpdateSettings { it.copy(pillWidthDp = w) } }
                        )
                        LabeledSlider(
                            label = "Idle Pill Height",
                            valueDisplay = "${settings.pillHeightDp.roundToInt()} dp",
                            value = settings.pillHeightDp,
                            range = 28f..48f,
                            onValueChange = { h -> onUpdateSettings { it.copy(pillHeightDp = h) } }
                        )
                        LabeledSlider(
                            label = "Horizontal Offset",
                            valueDisplay = "${settings.horizontalOffsetDp.roundToInt()} dp",
                            value = settings.horizontalOffsetDp,
                            range = -60f..60f,
                            onValueChange = { x -> onUpdateSettings { it.copy(horizontalOffsetDp = x) } }
                        )
                        LabeledSlider(
                            label = "Vertical Top Offset",
                            valueDisplay = "${settings.verticalOffsetDp.roundToInt()} dp",
                            value = settings.verticalOffsetDp,
                            range = 0f..48f,
                            onValueChange = { y -> onUpdateSettings { it.copy(verticalOffsetDp = y) } }
                        )
                    }
                }
            }

            // Animation & Haptics
            item {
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
                            text = "Animation & Feedback",
                            style = MaterialTheme.typography.titleMedium
                        )
                        LabeledSlider(
                            label = "Spring Speed",
                            valueDisplay = String.format("%.1fx", settings.animationSpeed),
                            value = settings.animationSpeed,
                            range = 0.5f..1.8f,
                            onValueChange = { s -> onUpdateSettings { it.copy(animationSpeed = s) } }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Haptic Feedback", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Subtle tactile pulse when expanding or tapping controls",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.hapticFeedbackEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings { it.copy(hapticFeedbackEnabled = enabled) }
                                },
                                modifier = Modifier.testTag("haptic_switch")
                            )
                        }
                    }
                }
            }

            // Theme & Boot
            item {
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
                            text = "Appearance & System",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Island Finish",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IslandThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.islandTheme == mode,
                                    onClick = { onSelectIslandTheme(mode) },
                                    label = { Text(mode.displayName) }
                                )
                            }
                        }

                        Text(
                            text = "App Theme",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.appTheme == mode,
                                    onClick = { onSelectAppTheme(mode) },
                                    label = { Text(mode.displayName) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Start on Device Boot", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Automatically restore the floating pill after restart",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.startOnBoot,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings { it.copy(startOnBoot = enabled) }
                                },
                                modifier = Modifier.testTag("start_on_boot_switch")
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueDisplay: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = valueDisplay,
                color = ElectricCyan,
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelMedium
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}
