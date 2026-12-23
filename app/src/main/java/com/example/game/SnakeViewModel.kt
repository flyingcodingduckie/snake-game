package com.example.game

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffects
import com.example.data.GamePreferences
import com.example.data.GamePreferencesRepository
import com.example.ui.theme.ArenaTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class GameHapticEvent {
  TURN,
  EAT,
  BONUS,
  CRASH,
}

class SnakeViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = GamePreferencesRepository(application.applicationContext)
  private val soundEffects = SoundEffects()

  val preferences: StateFlow<GamePreferences> = repository.preferences
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = GamePreferences(),
    )

  private val _gameState = MutableStateFlow(GameState())
  val gameState: StateFlow<GameState> = _gameState.asStateFlow()

  private val _hapticEvents = MutableSharedFlow<GameHapticEvent>(extraBufferCapacity = 8)
  val hapticEvents: SharedFlow<GameHapticEvent> = _hapticEvents.asSharedFlow()

  private val _showSettings = MutableStateFlow(false)
  val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

  private val directionQueue = ArrayDeque<Direction>()
  private var gameLoopJob: Job? = null
  private var effectIdCounter = 0L
  private var wasPlayingBeforeSettings = false

  fun startGame() {
    val prefs = preferences.value
    val gridSize = DEFAULT_GRID_SIZE
    val obstacles = if (prefs.selectedMode == GameMode.MAZE) buildMazeObstacles(gridSize) else emptySet()
    val snake = initialSnake(gridSize)
    val apple = spawnFreeCell(gridSize, snake.toSet() + obstacles)
    val now = SystemClock.elapsedRealtime()
    directionQueue.clear()

    _showSettings.value = false
    wasPlayingBeforeSettings = false
    _gameState.value = GameState(
      gridSize = gridSize,
      phase = GamePhase.PLAYING,
      snake = snake,
      previousSnake = snake,
      direction = Direction.RIGHT,
      apple = apple,
      bonusFruit = null,
      obstacles = obstacles,
      score = 0,
      applesEaten = 0,
      combo = 0,
      lastAppleEatTimeMs = 0L,
      tickMs = prefs.selectedSpeed.baseTickMs,
      lastTickTimeMs = now,
      isNewBest = false,
      crashReason = null,
      tongueFlickTimeMs = now + 2200L,
    )
    startLoop()
  }

  fun returnToMenu() {
    gameLoopJob?.cancel()
    directionQueue.clear()
    val prefs = preferences.value
    val obstacles = if (prefs.selectedMode == GameMode.MAZE) buildMazeObstacles(DEFAULT_GRID_SIZE) else emptySet()
    val snake = initialSnake(DEFAULT_GRID_SIZE)
    _gameState.value = GameState(
      gridSize = DEFAULT_GRID_SIZE,
      phase = GamePhase.MENU,
      snake = snake,
      previousSnake = snake,
      direction = Direction.RIGHT,
      apple = spawnFreeCell(DEFAULT_GRID_SIZE, snake.toSet() + obstacles),
      obstacles = obstacles,
      tickMs = prefs.selectedSpeed.baseTickMs,
    )
  }

  fun togglePause() {
    val current = _gameState.value
    when (current.phase) {
      GamePhase.PLAYING -> {
        gameLoopJob?.cancel()
        _gameState.update { it.copy(phase = GamePhase.PAUSED) }
      }
      GamePhase.PAUSED -> {
        val now = SystemClock.elapsedRealtime()
        _gameState.update { state ->
          // Shift bonus fruit deadline so pausing never steals bonus time
          val adjustedBonus = state.bonusFruit?.let {
            val remaining = (it.spawnTimeMs + it.lifetimeMs - state.lastTickTimeMs).coerceAtLeast(800L)
            it.copy(spawnTimeMs = now - (it.lifetimeMs - remaining))
          }
          state.copy(
            phase = GamePhase.PLAYING,
            lastTickTimeMs = now,
            bonusFruit = adjustedBonus,
          )
        }
        startLoop()
      }
      else -> Unit
    }
  }

  fun pauseIfPlaying() {
    if (_gameState.value.phase == GamePhase.PLAYING) {
      gameLoopJob?.cancel()
      _gameState.update { it.copy(phase = GamePhase.PAUSED) }
    }
  }

  fun openSettings() {
    if (_gameState.value.phase == GamePhase.PLAYING) {
      wasPlayingBeforeSettings = true
      pauseIfPlaying()
    } else {
      wasPlayingBeforeSettings = false
    }
    _showSettings.value = true
  }

  fun closeSettings() {
    _showSettings.value = false
    if (wasPlayingBeforeSettings && _gameState.value.phase == GamePhase.PAUSED) {
      wasPlayingBeforeSettings = false
      togglePause()
    }
  }

  fun requestDirection(newDir: Direction) {
    val state = _gameState.value
    if (state.phase != GamePhase.PLAYING) return

    val lastPlanned = directionQueue.lastOrNull() ?: state.direction
    if (newDir == lastPlanned || newDir.isOpposite(lastPlanned)) return
    if (directionQueue.size >= 2) {
      directionQueue.removeLast()
    }
    directionQueue.addLast(newDir)
    if (preferences.value.hapticsEnabled) {
      _hapticEvents.tryEmit(GameHapticEvent.TURN)
    }
  }

  fun selectMode(mode: GameMode) {
    viewModelScope.launch {
      repository.setMode(mode)
      if (_gameState.value.phase == GamePhase.MENU) {
        val obstacles = if (mode == GameMode.MAZE) buildMazeObstacles(DEFAULT_GRID_SIZE) else emptySet()
        val snake = initialSnake(DEFAULT_GRID_SIZE)
        _gameState.update {
          it.copy(
            obstacles = obstacles,
            snake = snake,
            previousSnake = snake,
            apple = spawnFreeCell(DEFAULT_GRID_SIZE, snake.toSet() + obstacles),
          )
        }
      }
    }
  }

  fun selectSpeed(speed: GameSpeed) {
    viewModelScope.launch {
      repository.setSpeed(speed)
      if (_gameState.value.phase == GamePhase.MENU) {
        _gameState.update { it.copy(tickMs = speed.baseTickMs) }
      }
    }
  }

  fun selectTheme(theme: ArenaTheme) {
    viewModelScope.launch { repository.setTheme(theme) }
  }

  fun setShowDpad(show: Boolean) {
    viewModelScope.launch { repository.setShowDpad(show) }
  }

  fun setSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setSoundEnabled(enabled) }
  }

  fun setHapticsEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setHapticsEnabled(enabled) }
  }

  fun setShowGridLines(show: Boolean) {
    viewModelScope.launch { repository.setShowGridLines(show) }
  }

  fun resetScores() {
    viewModelScope.launch { repository.resetScores() }
  }

  private fun startLoop() {
    gameLoopJob?.cancel()
    gameLoopJob = viewModelScope.launch {
      while (true) {
        val waitMs = _gameState.value.tickMs
        delay(waitMs)
        if (_gameState.value.phase != GamePhase.PLAYING) break
        stepGame()
      }
    }
  }

  private fun stepGame() {
    val state = _gameState.value
    val prefs = preferences.value
    val now = SystemClock.elapsedRealtime()
    val nextDir = directionQueue.removeFirstOrNull() ?: state.direction
    val head = state.snake.first()
    var nextHead = head + nextDir

    // Handle wall behavior based on mode
    if (prefs.selectedMode == GameMode.WRAP) {
      val wrappedX = (nextHead.x + state.gridSize) % state.gridSize
      val wrappedY = (nextHead.y + state.gridSize) % state.gridSize
      nextHead = GridPoint(wrappedX, wrappedY)
    } else if (nextHead.x !in 0 until state.gridSize || nextHead.y !in 0 until state.gridSize) {
      handleGameOver(state, CrashReason.WALL, head, now)
      return
    }

    // Check maze obstacle hit
    if (nextHead in state.obstacles) {
      handleGameOver(state, CrashReason.OBSTACLE, nextHead, now)
      return
    }

    val ateApple = nextHead == state.apple
    val ateBonus = state.bonusFruit?.let { it.position == nextHead && it.remainingFraction(now) > 0f } == true
    val willGrow = ateApple || ateBonus

    // Tail vacates its cell on non-growth ticks so moving into tail tip is fair
    val bodyToCheck = if (willGrow) state.snake else state.snake.dropLast(1)
    if (nextHead in bodyToCheck) {
      handleGameOver(state, CrashReason.SELF, nextHead, now)
      return
    }

    val newSnake = buildList {
      add(nextHead)
      addAll(if (willGrow) state.snake else state.snake.dropLast(1))
    }

    var newScore = state.score
    var newApples = state.applesEaten
    var newCombo = state.combo
    var newLastEat = state.lastAppleEatTimeMs
    var newApple = state.apple
    var newBonus = state.bonusFruit?.takeIf { it.remainingFraction(now) > 0f }
    var newTickMs = state.tickMs
    var eatFlash = state.eatFlashTimeMs
    val activeParticles = state.particles.filter { now - it.spawnTimeMs < it.durationMs }.toMutableList()
    val activePopups = state.floatingScores.filter { now - it.spawnTimeMs < it.durationMs }.toMutableList()

    val occupied = newSnake.toSet() + state.obstacles

    if (ateApple) {
      newApples += 1
      val isQuickCombo = (now - state.lastAppleEatTimeMs) in 1L..4200L
      newCombo = if (isQuickCombo) (state.combo + 1).coerceAtMost(5) else 1
      newLastEat = now
      val points = (10 + (newCombo - 1) * 5) * prefs.selectedSpeed.scoreMultiplier
      newScore += points
      eatFlash = now

      val speedSpec = prefs.selectedSpeed
      newTickMs = (speedSpec.baseTickMs - newApples * speedSpec.stepReductionMs)
        .coerceAtLeast(speedSpec.minTickMs)

      val excludedForApple = occupied + setOfNotNull(newBonus?.position)
      newApple = spawnFreeCell(state.gridSize, excludedForApple)

      activeParticles += createBurst(nextHead, now, count = 12, isBonus = false)
      activePopups += FloatingScore(
        id = ++effectIdCounter,
        gridX = nextHead.x + 0.5f,
        gridY = nextHead.y + 0.2f,
        text = if (newCombo >= 2) "+$points ×$newCombo" else "+$points",
        spawnTimeMs = now,
      )

      if (prefs.soundEnabled) soundEffects.playEat(newCombo)
      if (prefs.hapticsEnabled) _hapticEvents.tryEmit(GameHapticEvent.EAT)

      // Spawn a golden bonus fruit every 5 apples if none is active
      if (newBonus == null && newApples % 5 == 0 && occupied.size < state.gridSize * state.gridSize - 4) {
        val bonusPos = spawnFreeCell(state.gridSize, occupied + newApple)
        newBonus = BonusFruit(
          position = bonusPos,
          spawnTimeMs = now,
          lifetimeMs = 6800L,
        )
      }
    }

    if (ateBonus) {
      val bonusPoints = 35 * prefs.selectedSpeed.scoreMultiplier
      newScore += bonusPoints
      newBonus = null
      eatFlash = now

      activeParticles += createBurst(nextHead, now, count = 20, isBonus = true)
      activePopups += FloatingScore(
        id = ++effectIdCounter,
        gridX = nextHead.x + 0.5f,
        gridY = nextHead.y + 0.2f,
        text = "+$bonusPoints",
        spawnTimeMs = now,
        durationMs = 1050L,
        isBonus = true,
      )

      if (prefs.soundEnabled) soundEffects.playBonus()
      if (prefs.hapticsEnabled) _hapticEvents.tryEmit(GameHapticEvent.BONUS)
    }

    // Periodic playful tongue flick
    val nextFlick = if (now >= state.tongueFlickTimeMs + 420L) {
      now + Random.nextLong(2400L, 4800L)
    } else {
      state.tongueFlickTimeMs
    }

    _gameState.value = state.copy(
      snake = newSnake,
      previousSnake = state.snake,
      direction = nextDir,
      apple = newApple,
      bonusFruit = newBonus,
      score = newScore,
      applesEaten = newApples,
      combo = newCombo,
      lastAppleEatTimeMs = newLastEat,
      tickMs = newTickMs,
      lastTickTimeMs = now,
      tongueFlickTimeMs = nextFlick,
      particles = activeParticles,
      floatingScores = activePopups,
      eatFlashTimeMs = eatFlash,
    )
  }

  private fun handleGameOver(
    state: GameState,
    reason: CrashReason,
    impactPoint: GridPoint,
    now: Long,
  ) {
    gameLoopJob?.cancel()
    val prefs = preferences.value
    val previousBest = prefs.bestFor(prefs.selectedMode)
    val isNewBest = state.score > previousBest && state.score > 0
    val crashParticles = state.particles.filter { now - it.spawnTimeMs < it.durationMs } +
      createBurst(impactPoint, now, count = 24, isBonus = false, isCrash = true)

    _gameState.value = state.copy(
      phase = GamePhase.GAME_OVER,
      crashReason = reason,
      crashTimeMs = now,
      isNewBest = isNewBest,
      particles = crashParticles,
    )

    if (prefs.soundEnabled) {
      if (isNewBest) soundEffects.playNewBest() else soundEffects.playGameOver()
    }
    if (prefs.hapticsEnabled) {
      _hapticEvents.tryEmit(GameHapticEvent.CRASH)
    }

    viewModelScope.launch {
      repository.recordGameResult(
        mode = prefs.selectedMode,
        score = state.score,
        applesEaten = state.applesEaten,
      )
    }
  }

  private fun spawnFreeCell(gridSize: Int, excluded: Set<GridPoint>): GridPoint {
    val free = ArrayList<GridPoint>(gridSize * gridSize)
    for (y in 0 until gridSize) {
      for (x in 0 until gridSize) {
        val pt = GridPoint(x, y)
        if (pt !in excluded) free.add(pt)
      }
    }
    return if (free.isNotEmpty()) free[Random.nextInt(free.size)] else GridPoint(0, 0)
  }

  private fun createBurst(
    point: GridPoint,
    now: Long,
    count: Int,
    isBonus: Boolean,
    isCrash: Boolean = false,
  ): List<Particle> = List(count) { i ->
    val angle = (i.toFloat() / count) * (Math.PI.toFloat() * 2f) + Random.nextFloat() * 0.45f
    val speed = if (isCrash) {
      Random.nextFloat() * 4.5f + 1.8f
    } else if (isBonus) {
      Random.nextFloat() * 4.2f + 1.4f
    } else {
      Random.nextFloat() * 3.0f + 1.0f
    }
    Particle(
      id = ++effectIdCounter,
      startX = point.x + 0.5f,
      startY = point.y + 0.5f,
      vx = cos(angle) * speed,
      vy = sin(angle) * speed,
      radius = if (isBonus) Random.nextFloat() * 0.14f + 0.08f else Random.nextFloat() * 0.12f + 0.06f,
      spawnTimeMs = now,
      durationMs = if (isCrash) 680L else 520L,
      isBonus = isBonus,
      isCrash = isCrash,
    )
  }

  override fun onCleared() {
    super.onCleared()
    gameLoopJob?.cancel()
    soundEffects.release()
  }
}
