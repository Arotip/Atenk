package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val ArotipDarkColorScheme =
  darkColorScheme(
    primary = ArotipBlue,
    onPrimary = ArotipTextPrimary,
    primaryContainer = ArotipBlueContainer,
    onPrimaryContainer = ArotipBlueBright,
    secondary = ArotipCyan,
    onSecondary = ArotipBackground,
    secondaryContainer = ArotipSurfaceContainerHigh,
    onSecondaryContainer = ArotipTextPrimary,
    tertiary = ArotipAmber,
    onTertiary = ArotipBackground,
    tertiaryContainer = ArotipAmberContainer,
    onTertiaryContainer = ArotipAmber,
    background = ArotipBackground,
    onBackground = ArotipTextPrimary,
    surface = ArotipSurface,
    onSurface = ArotipTextPrimary,
    surfaceVariant = ArotipSurfaceContainer,
    onSurfaceVariant = ArotipTextSecondary,
    surfaceContainer = ArotipSurfaceContainer,
    surfaceContainerHigh = ArotipSurfaceContainerHigh,
    outline = ArotipOutline,
    outlineVariant = ArotipOutline.copy(alpha = 0.6f),
    error = ArotipRed,
    onError = ArotipTextPrimary,
    errorContainer = ArotipRedContainer,
    onErrorContainer = ArotipRed,
  )

private val ArotipShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun ArotipServiceTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = ArotipDarkColorScheme,
    typography = AppTypography,
    shapes = ArotipShapes,
    content = content,
  )
}
