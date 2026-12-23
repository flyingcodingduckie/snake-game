package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.Direction
import com.example.game.GameHapticEvent
import com.example.game.GamePhase
import com.example.game.SnakeViewModel
import com.example.ui.components.ArcadeDPad
import com.example.ui.components.GameHudBar
import com.example.ui.components.GameOverOverlay
import com.example.ui.components.MenuOverlay
import com.example.ui.components.PauseOverlay
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.SnakeBoardCanvas
import com.example.ui.components.showsOverlayDim
import com.example.ui.theme.LocalArenaPalette

@Composable
fun SnakeGameScreen(viewModel: SnakeViewModel) {
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val state by viewModel.gameState.collectAsStateWithLifecycle()
  val showSettings by viewModel.showSettings.collectAsStateWithLifecycle()
  val palette = LocalArenaPalette.current
  val haptics = LocalHapticFeedback.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val focusRequester = remember { FocusRequester() }

  // Auto-pause cleanly when the app goes to background
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
        viewModel.pauseIfPlaying()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Handle back button gracefully during gameplay/pause
  BackHandler(enabled = state.phase == GamePhase.PLAYING || state.phase == GamePhase.PAUSED) {
    when (state.phase) {
      GamePhase.PLAYING -> viewModel.togglePause()
      GamePhase.PAUSED -> viewModel.returnToMenu()
      else -> Unit
    }
  }

  // Trigger tactile haptics on game events
  LaunchedEffect(viewModel) {
    viewModel.hapticEvents.collect { event ->
      when (event) {
        GameHapticEvent.TURN -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        GameHapticEvent.EAT -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        GameHapticEvent.BONUS -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        GameHapticEvent.CRASH -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      }
    }
  }

  // Request focus for hardware keyboard support (arrow keys / WASD / space)
  LaunchedEffect(Unit) {
    runCatching { focusRequester.requestFocus() }
  }

  val bgColor by animateColorAsState(palette.appBackground, label = "appBg")
  val bestScore = prefs.bestFor(prefs.selectedMode)

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            bgColor,
            palette.surface.copy(alpha = if (palette.isLight) 0.55f else 0.35f),
            bgColor,
          ),
        ),
      )
      .focusRequester(focusRequester)
      .focusable()
      .onPreviewKeyEvent { keyEvent ->
        if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
        when (keyEvent.key) {
          Key.DirectionUp, Key.W -> {
            viewModel.requestDirection(Direction.UP)
            true
          }
          Key.DirectionDown, Key.S -> {
            viewModel.requestDirection(Direction.DOWN)
            true
          }
          Key.DirectionLeft, Key.A -> {
            viewModel.requestDirection(Direction.LEFT)
            true
          }
          Key.DirectionRight, Key.D -> {
            viewModel.requestDirection(Direction.RIGHT)
            true
          }
          Key.Spacebar -> {
            when (state.phase) {
              GamePhase.PLAYING, GamePhase.PAUSED -> viewModel.togglePause()
              GamePhase.MENU, GamePhase.GAME_OVER -> viewModel.startGame()
            }
            true
          }
          else -> false
        }
      }
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    val isWide = maxWidth >= 600.dp && maxWidth > maxHeight

    val boardCanvas: @Composable (Modifier) -> Unit = { boardModifier ->
      Box(
        modifier = boardModifier,
        contentAlignment = Alignment.Center,
      ) {
        SnakeBoardCanvas(
          state = state,
          mode = prefs.selectedMode,
          showGridLines = prefs.showGridLines,
          onSwipeDirection = viewModel::requestDirection,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    if (isWide) {
      // Adaptive landscape / tablet side-by-side arena layout
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .weight(1.15f)
            .fillMaxHeight(),
          contentAlignment = Alignment.Center,
        ) {
          boardCanvas(Modifier.widthIn(max = 520.dp))
        }

        Column(
          modifier = Modifier
            .weight(0.85f)
            .fillMaxHeight()
            .widthIn(max = 360.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          GameHudBar(
            score = state.score,
            bestScore = bestScore,
            snakeLength = state.snake.size,
            mode = prefs.selectedMode,
            phase = state.phase,
            soundEnabled = prefs.soundEnabled,
            onTogglePause = viewModel::togglePause,
            onToggleSound = { viewModel.setSoundEnabled(!prefs.soundEnabled) },
            onOpenSettings = viewModel::openSettings,
          )

          if (prefs.showDpad) {
            ArcadeDPad(
              onDirection = viewModel::requestDirection,
              modifier = Modifier.padding(vertical = 8.dp),
            )
          } else {
            Text(
              text = stringResource(R.string.hint_swipe),
              style = MaterialTheme.typography.bodyMedium,
              color = palette.onSurfaceMuted,
              textAlign = TextAlign.Center,
            )
          }
          Spacer(modifier = Modifier.width(1.dp))
        }
      }
    } else {
      // Vertical handheld layout
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        GameHudBar(
          score = state.score,
          bestScore = bestScore,
          snakeLength = state.snake.size,
          mode = prefs.selectedMode,
          phase = state.phase,
          soundEnabled = prefs.soundEnabled,
          onTogglePause = viewModel::togglePause,
          onToggleSound = { viewModel.setSoundEnabled(!prefs.soundEnabled) },
          onOpenSettings = viewModel::openSettings,
          modifier = Modifier.widthIn(max = 520.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .widthIn(max = 520.dp),
          contentAlignment = Alignment.Center,
        ) {
          boardCanvas(Modifier.fillMaxWidth())
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (prefs.showDpad) {
          ArcadeDPad(
            onDirection = viewModel::requestDirection,
            modifier = Modifier.padding(bottom = 6.dp),
          )
        } else {
          Text(
            text = stringResource(R.string.hint_swipe),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurfaceMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 18.dp),
          )
        }
      }
    }

    // Full-screen dim scrim and centered modal overlays so cards never clip on compact phones
    if (state.phase.showsOverlayDim()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(palette.appBackground.copy(alpha = if (palette.isLight) 0.45f else 0.56f)),
        contentAlignment = Alignment.Center,
      ) {
        MenuOverlay(
          visible = state.phase == GamePhase.MENU,
          selectedMode = prefs.selectedMode,
          selectedSpeed = prefs.selectedSpeed,
          bestForMode = bestScore,
          onSelectMode = viewModel::selectMode,
          onSelectSpeed = viewModel::selectSpeed,
          onPlay = viewModel::startGame,
          onOpenSettings = viewModel::openSettings,
        )

        PauseOverlay(
          visible = state.phase == GamePhase.PAUSED,
          onResume = viewModel::togglePause,
          onRestart = viewModel::startGame,
          onMenu = viewModel::returnToMenu,
        )

        GameOverOverlay(
          visible = state.phase == GamePhase.GAME_OVER,
          score = state.score,
          bestScore = bestScore,
          isNewBest = state.isNewBest,
          applesEaten = state.applesEaten,
          crashReason = state.crashReason,
          onPlayAgain = viewModel::startGame,
          onMenu = viewModel::returnToMenu,
        )
      }
    }
  }

  if (showSettings) {
    SettingsBottomSheet(
      prefs = prefs,
      onSelectMode = viewModel::selectMode,
      onSelectSpeed = viewModel::selectSpeed,
      onSelectTheme = viewModel::selectTheme,
      onToggleDpad = viewModel::setShowDpad,
      onToggleSound = viewModel::setSoundEnabled,
      onToggleHaptics = viewModel::setHapticsEnabled,
      onToggleGridLines = viewModel::setShowGridLines,
      onResetScores = viewModel::resetScores,
      onDismiss = viewModel::closeSettings,
    )
  }
}
