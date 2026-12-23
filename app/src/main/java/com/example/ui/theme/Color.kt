package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class ArenaTheme(val id: String) {
  EMERALD("emerald"),
  RETRO("retro"),
  SUNSET("sunset");

  companion object {
    fun fromId(id: String): ArenaTheme =
      entries.firstOrNull { it.id == id } ?: EMERALD
  }
}

@Immutable
data class ArenaPalette(
  val appBackground: Color,
  val surface: Color,
  val surfaceVariant: Color,
  val onSurface: Color,
  val onSurfaceMuted: Color,
  val outline: Color,
  val accent: Color,
  val onAccent: Color,
  val boardBackground: Color,
  val boardTileAlt: Color,
  val boardGridLine: Color,
  val boardBorder: Color,
  val boardBorderGlow: Color,
  val snakeHead: Color,
  val snakeBodyStart: Color,
  val snakeBodyEnd: Color,
  val snakeEye: Color,
  val snakePupil: Color,
  val snakeHighlight: Color,
  val apple: Color,
  val appleHighlight: Color,
  val appleLeaf: Color,
  val bonusFruit: Color,
  val bonusGlow: Color,
  val obstacleFill: Color,
  val obstacleEdge: Color,
  val danger: Color,
  val isLight: Boolean,
  val isPixelStyle: Boolean = false,
)

val EmeraldPalette = ArenaPalette(
  appBackground = Color(0xFF07110E),
  surface = Color(0xFF0F201A),
  surfaceVariant = Color(0xFF162D25),
  onSurface = Color(0xFFEAF7F1),
  onSurfaceMuted = Color(0xFF8AB0A0),
  outline = Color(0xFF234538),
  accent = Color(0xFF4EF088),
  onAccent = Color(0xFF062112),
  boardBackground = Color(0xFF0A1713),
  boardTileAlt = Color(0xFF0D1D18),
  boardGridLine = Color(0xFF152A23),
  boardBorder = Color(0xFF2C5C49),
  boardBorderGlow = Color(0x554EF088),
  snakeHead = Color(0xFF6CFF9F),
  snakeBodyStart = Color(0xFF3CE87A),
  snakeBodyEnd = Color(0xFF0E8F50),
  snakeEye = Color(0xFF07160F),
  snakePupil = Color(0xFFEAF7F1),
  snakeHighlight = Color(0x55FFFFFF),
  apple = Color(0xFFFF5468),
  appleHighlight = Color(0xFFFF9BA6),
  appleLeaf = Color(0xFF61E886),
  bonusFruit = Color(0xFFFFD166),
  bonusGlow = Color(0x66FFD166),
  obstacleFill = Color(0xFF1E3A30),
  obstacleEdge = Color(0xFF3A6B58),
  danger = Color(0xFFFF5C6C),
  isLight = false,
)

val RetroLcdPalette = ArenaPalette(
  appBackground = Color(0xFFB7C995),
  surface = Color(0xFFA7BA84),
  surfaceVariant = Color(0xFF96AA72),
  onSurface = Color(0xFF1A2611),
  onSurfaceMuted = Color(0xFF3A4D2A),
  outline = Color(0xFF6F844D),
  accent = Color(0xFF223316),
  onAccent = Color(0xFFD7E5B8),
  boardBackground = Color(0xFFC4D6A2),
  boardTileAlt = Color(0xFFBCD098),
  boardGridLine = Color(0xFFA7BA83),
  boardBorder = Color(0xFF2A3D1C),
  boardBorderGlow = Color(0x332A3D1C),
  snakeHead = Color(0xFF1B2911),
  snakeBodyStart = Color(0xFF263819),
  snakeBodyEnd = Color(0xFF3A5226),
  snakeEye = Color(0xFFC4D6A2),
  snakePupil = Color(0xFF1B2911),
  snakeHighlight = Color(0x28FFFFFF),
  apple = Color(0xFF2E3F18),
  appleHighlight = Color(0xFF566E35),
  appleLeaf = Color(0xFF1B2911),
  bonusFruit = Color(0xFF14210B),
  bonusGlow = Color(0x44263819),
  obstacleFill = Color(0xFF5A6E3B),
  obstacleEdge = Color(0xFF2A3D1C),
  danger = Color(0xFF6E1E14),
  isLight = true,
  isPixelStyle = true,
)

val SunsetNeonPalette = ArenaPalette(
  appBackground = Color(0xFF100B1E),
  surface = Color(0xFF1B1330),
  surfaceVariant = Color(0xFF271B45),
  onSurface = Color(0xFFF9EEFF),
  onSurfaceMuted = Color(0xFFB39ED1),
  outline = Color(0xFF3E2C66),
  accent = Color(0xFFFF9A4D),
  onAccent = Color(0xFF230F02),
  boardBackground = Color(0xFF150E27),
  boardTileAlt = Color(0xFF19112F),
  boardGridLine = Color(0xFF281C47),
  boardBorder = Color(0xFF5C3E8F),
  boardBorderGlow = Color(0x55FF9A4D),
  snakeHead = Color(0xFFFFBE6B),
  snakeBodyStart = Color(0xFFFF8547),
  snakeBodyEnd = Color(0xFFB53B82),
  snakeEye = Color(0xFF180C26),
  snakePupil = Color(0xFFFFF4FA),
  snakeHighlight = Color(0x44FFFFFF),
  apple = Color(0xFF3BE8E8),
  appleHighlight = Color(0xFFB8FFFF),
  appleLeaf = Color(0xFFFF9A4D),
  bonusFruit = Color(0xFFFFE066),
  bonusGlow = Color(0x66FFE066),
  obstacleFill = Color(0xFF332259),
  obstacleEdge = Color(0xFF6E4CB0),
  danger = Color(0xFFFF5C8A),
  isLight = false,
)

fun ArenaTheme.toPalette(): ArenaPalette = when (this) {
  ArenaTheme.EMERALD -> EmeraldPalette
  ArenaTheme.RETRO -> RetroLcdPalette
  ArenaTheme.SUNSET -> SunsetNeonPalette
}
