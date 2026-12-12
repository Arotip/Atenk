package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BoosterDarkColorScheme =
  darkColorScheme(
    primary = BoosterEmerald,
    onPrimary = BoosterEmeraldDarkText,
    primaryContainer = BoosterEmeraldContainer,
    onPrimaryContainer = BoosterEmerald,
    secondary = BoosterSecondaryBtn,
    onSecondary = BoosterTextPrimary,
    secondaryContainer = BoosterPanelHigh,
    onSecondaryContainer = BoosterTextPrimary,
    tertiary = BoosterAmber,
    onTertiary = BoosterBg,
    tertiaryContainer = BoosterAmberContainer,
    onTertiaryContainer = BoosterAmber,
    background = BoosterBg,
    onBackground = BoosterTextPrimary,
    surface = BoosterSurface,
    onSurface = BoosterTextPrimary,
    surfaceVariant = BoosterPanel,
    onSurfaceVariant = BoosterTextMuted,
    surfaceContainer = BoosterPanel,
    surfaceContainerHigh = BoosterPanelHigh,
    outline = BoosterOutline,
    outlineVariant = BoosterOutline.copy(alpha = 0.6f),
    error = BoosterRed,
    onError = BoosterTextPrimary,
    errorContainer = BoosterRedContainer,
    onErrorContainer = BoosterRed,
  )

private val BoosterShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun ProductBoosterTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = BoosterDarkColorScheme,
    typography = AppTypography,
    shapes = BoosterShapes,
    content = content,
  )
}
