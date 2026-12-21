package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CalmaSomDarkColorScheme = darkColorScheme(
    primary = TealCalm,
    onPrimary = OnTealCalm,
    primaryContainer = TealContainer,
    onPrimaryContainer = TealCalm,
    secondary = LavenderBreath,
    onSecondary = OnLavenderBreath,
    secondaryContainer = LavenderContainer,
    onSecondaryContainer = LavenderBreath,
    tertiary = AmberSafety,
    onTertiary = OnAmberSafety,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberSafety,
    error = CoralAlert,
    onError = OnCoralAlert,
    errorContainer = CoralContainer,
    onErrorContainer = CoralAlert,
    background = NightBase,
    onBackground = TextPrimary,
    surface = NightSurface,
    onSurface = TextPrimary,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = NightBase,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceElevated,
    surfaceContainerHigh = NightSurfaceHighest,
    surfaceContainerHighest = NightSurfaceHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineSubtle
)

val CalmaSomShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CalmaSomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CalmaSomDarkColorScheme,
        typography = CalmaSomTypography,
        shapes = CalmaSomShapes,
        content = content
    )
}
