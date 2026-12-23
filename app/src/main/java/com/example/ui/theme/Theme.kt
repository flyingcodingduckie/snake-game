package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalArenaPalette = staticCompositionLocalOf { EmeraldPalette }

private val SerpentShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SerpentTheme(
  arenaTheme: ArenaTheme = ArenaTheme.EMERALD,
  content: @Composable () -> Unit,
) {
  val palette = arenaTheme.toPalette()
  val colorScheme = if (palette.isLight) {
    lightColorScheme(
      primary = palette.accent,
      onPrimary = palette.onAccent,
      primaryContainer = palette.surfaceVariant,
      onPrimaryContainer = palette.onSurface,
      secondary = palette.apple,
      onSecondary = palette.onAccent,
      tertiary = palette.bonusFruit,
      background = palette.appBackground,
      onBackground = palette.onSurface,
      surface = palette.surface,
      onSurface = palette.onSurface,
      surfaceVariant = palette.surfaceVariant,
      onSurfaceVariant = palette.onSurfaceMuted,
      outline = palette.outline,
      error = palette.danger,
      onError = palette.onAccent,
    )
  } else {
    darkColorScheme(
      primary = palette.accent,
      onPrimary = palette.onAccent,
      primaryContainer = palette.surfaceVariant,
      onPrimaryContainer = palette.accent,
      secondary = palette.apple,
      onSecondary = palette.onSurface,
      tertiary = palette.bonusFruit,
      background = palette.appBackground,
      onBackground = palette.onSurface,
      surface = palette.surface,
      onSurface = palette.onSurface,
      surfaceVariant = palette.surfaceVariant,
      onSurfaceVariant = palette.onSurfaceMuted,
      outline = palette.outline,
      error = palette.danger,
      onError = palette.onSurface,
    )
  }

  CompositionLocalProvider(LocalArenaPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = SerpentShapes,
      content = content,
    )
  }
}
