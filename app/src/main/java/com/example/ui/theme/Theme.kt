package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MinecraftSkinDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF122C66),
    onPrimaryContainer = IceWhite,
    secondary = NeonCyan,
    onSecondary = Color(0xFF001F29),
    secondaryContainer = Color(0xFF0A3248),
    onSecondaryContainer = NeonCyanSoft,
    tertiary = ElectricBlueBright,
    onTertiary = Color.White,
    background = DeepNavyBg,
    onBackground = IceWhite,
    surface = MidnightSurface,
    onSurface = IceWhite,
    surfaceVariant = CardNavySurface,
    onSurfaceVariant = MutedBlueGrey,
    surfaceContainerLowest = Color(0xFF03060F),
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = CardNavySurface,
    surfaceContainerHigh = ElevatedNavySurface,
    surfaceContainerHighest = Color(0xFF1D305E),
    outline = NeonBorderBlue,
    outlineVariant = Color(0xFF192A54),
    error = ErrorNeon,
    onError = Color(0xFF2B000A),
    errorContainer = Color(0xFF471222),
    onErrorContainer = Color(0xFFFFD9E0)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MinecraftSkinAiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MinecraftSkinDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
