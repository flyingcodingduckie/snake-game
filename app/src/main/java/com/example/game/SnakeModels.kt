package com.example.game

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.R

const val DEFAULT_GRID_SIZE = 18

@Immutable
data class GridPoint(val x: Int, val y: Int) {
  operator fun plus(dir: Direction): GridPoint = GridPoint(x + dir.dx, y + dir.dy)
}

enum class Direction(val dx: Int, val dy: Int) {
  UP(0, -1),
  DOWN(0, 1),
  LEFT(-1, 0),
  RIGHT(1, 0);

  fun isOpposite(other: Direction): Boolean = dx == -other.dx && dy == -other.dy
}

enum class GameMode(
  val id: String,
  @param:StringRes val labelRes: Int,
  @param:StringRes val descRes: Int,
) {
  CLASSIC("classic", R.string.mode_classic, R.string.mode_classic_desc),
  WRAP("wrap", R.string.mode_wrap, R.string.mode_wrap_desc),
  MAZE("maze", R.string.mode_maze, R.string.mode_maze_desc);

  companion object {
    fun fromId(id: String): GameMode = entries.firstOrNull { it.id == id } ?: CLASSIC
  }
}

enum class GameSpeed(
  val id: String,
  @param:StringRes val labelRes: Int,
  val baseTickMs: Long,
  val minTickMs: Long,
  val stepReductionMs: Long,
  val scoreMultiplier: Int,
) {
  CHILL("chill", R.string.speed_chill, 195L, 110L, 4L, 1),
  NORMAL("normal", R.string.speed_normal, 145L, 76L, 4L, 1),
  TURBO("turbo", R.string.speed_turbo, 102L, 58L, 3L, 2);

  companion object {
    fun fromId(id: String): GameSpeed = entries.firstOrNull { it.id == id } ?: NORMAL
  }
}

enum class GamePhase {
  MENU,
  PLAYING,
  PAUSED,
  GAME_OVER,
}

enum class CrashReason(@param:StringRes val labelRes: Int) {
  WALL(R.string.crash_wall),
  SELF(R.string.crash_self),
  OBSTACLE(R.string.crash_obstacle),
}

@Immutable
data class BonusFruit(
  val position: GridPoint,
  val spawnTimeMs: Long,
  val lifetimeMs: Long,
) {
  fun remainingFraction(nowMs: Long): Float {
    val elapsed = (nowMs - spawnTimeMs).coerceAtLeast(0L)
    return (1f - elapsed.toFloat() / lifetimeMs.toFloat()).coerceIn(0f, 1f)
  }
}

@Immutable
data class Particle(
  val id: Long,
  val startX: Float,
  val startY: Float,
  val vx: Float,
  val vy: Float,
  val radius: Float,
  val spawnTimeMs: Long,
  val durationMs: Long,
  val isBonus: Boolean,
  val isCrash: Boolean = false,
)

@Immutable
data class FloatingScore(
  val id: Long,
  val gridX: Float,
  val gridY: Float,
  val text: String,
  val spawnTimeMs: Long,
  val durationMs: Long = 850L,
  val isBonus: Boolean = false,
)

@Immutable
data class GameState(
  val gridSize: Int = DEFAULT_GRID_SIZE,
  val phase: GamePhase = GamePhase.MENU,
  val snake: List<GridPoint> = initialSnake(DEFAULT_GRID_SIZE),
  val previousSnake: List<GridPoint> = initialSnake(DEFAULT_GRID_SIZE),
  val direction: Direction = Direction.RIGHT,
  val apple: GridPoint = GridPoint(DEFAULT_GRID_SIZE - 5, DEFAULT_GRID_SIZE / 2),
  val bonusFruit: BonusFruit? = null,
  val obstacles: Set<GridPoint> = emptySet(),
  val score: Int = 0,
  val applesEaten: Int = 0,
  val combo: Int = 0,
  val lastAppleEatTimeMs: Long = 0L,
  val tickMs: Long = GameSpeed.NORMAL.baseTickMs,
  val lastTickTimeMs: Long = 0L,
  val isNewBest: Boolean = false,
  val crashReason: CrashReason? = null,
  val crashTimeMs: Long = 0L,
  val tongueFlickTimeMs: Long = 0L,
  val particles: List<Particle> = emptyList(),
  val floatingScores: List<FloatingScore> = emptyList(),
  val eatFlashTimeMs: Long = 0L,
)

fun initialSnake(gridSize: Int): List<GridPoint> {
  val midY = gridSize / 2
  val headX = (gridSize / 2) - 1
  return listOf(
    GridPoint(headX, midY),
    GridPoint(headX - 1, midY),
    GridPoint(headX - 2, midY),
    GridPoint(headX - 3, midY),
  )
}

fun buildMazeObstacles(gridSize: Int): Set<GridPoint> {
  val obs = mutableSetOf<GridPoint>()
  val c1 = 4
  val c2 = gridSize - 5
  val mid = gridSize / 2

  // Four symmetrical corner brackets leaving generous center lanes
  for (i in 0..3) {
    // Top-left
    obs += GridPoint(c1 + i, c1)
    obs += GridPoint(c1, c1 + i)
    // Top-right
    obs += GridPoint(c2 - i, c1)
    obs += GridPoint(c2, c1 + i)
    // Bottom-left
    obs += GridPoint(c1 + i, c2)
    obs += GridPoint(c1, c2 - i)
    // Bottom-right
    obs += GridPoint(c2 - i, c2)
    obs += GridPoint(c2, c2 - i)
  }

  // Two short side pillars well away from the starting snake row (mid)
  for (dx in -1..1) {
    obs += GridPoint(mid + dx, 2)
    obs += GridPoint(mid + dx, gridSize - 3)
  }

  return obs
}
