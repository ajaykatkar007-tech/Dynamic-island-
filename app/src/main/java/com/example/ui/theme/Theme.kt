package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DynamicPillDarkScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianBlack,
    primaryContainer = IndigoGlow.copy(alpha = 0.22f),
    onPrimaryContainer = TextPrimary,
    secondary = EmeraldPulse,
    onSecondary = ObsidianBlack,
    secondaryContainer = EmeraldPulse.copy(alpha = 0.16f),
    onSecondaryContainer = EmeraldPulse,
    tertiary = VioletAudio,
    onTertiary = ObsidianBlack,
    background = DeepVoid,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = ElevatedCard,
    outline = BorderHairline,
    error = CoralAlert,
    onError = ObsidianBlack
)

private val DynamicPillLightScheme = lightColorScheme(
    primary = CyanMuted,
    onPrimary = LightSurface,
    secondary = EmeraldPulse,
    onSecondary = ObsidianBlack,
    tertiary = IndigoGlow,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = BorderHairline.copy(alpha = 0.25f),
    error = CoralAlert
)

val DynamicPillShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun DynamicPillTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DynamicPillDarkScheme else DynamicPillLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = DynamicPillTypography,
        shapes = DynamicPillShapes,
        content = content
    )
}
