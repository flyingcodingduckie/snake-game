package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.GameMode
import com.example.game.GameSpeed
import com.example.ui.theme.ArenaTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "serpent_prefs")

data class GamePreferences(
  val selectedMode: GameMode = GameMode.CLASSIC,
  val selectedSpeed: GameSpeed = GameSpeed.NORMAL,
  val selectedTheme: ArenaTheme = ArenaTheme.EMERALD,
  val showDpad: Boolean = true,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val showGridLines: Boolean = true,
  val bestClassic: Int = 0,
  val bestWrap: Int = 0,
  val bestMaze: Int = 0,
  val totalGames: Int = 0,
  val totalApples: Int = 0,
) {
  fun bestFor(mode: GameMode): Int = when (mode) {
    GameMode.CLASSIC -> bestClassic
    GameMode.WRAP -> bestWrap
    GameMode.MAZE -> bestMaze
  }

  val overallBest: Int get() = maxOf(bestClassic, bestWrap, bestMaze)
}

class GamePreferencesRepository(private val context: Context) {
  private object Keys {
    val MODE = stringPreferencesKey("mode")
    val SPEED = stringPreferencesKey("speed")
    val THEME = stringPreferencesKey("theme")
    val SHOW_DPAD = booleanPreferencesKey("show_dpad")
    val SOUND = booleanPreferencesKey("sound")
    val HAPTICS = booleanPreferencesKey("haptics")
    val GRID_LINES = booleanPreferencesKey("grid_lines")
    val BEST_CLASSIC = intPreferencesKey("best_classic")
    val BEST_WRAP = intPreferencesKey("best_wrap")
    val BEST_MAZE = intPreferencesKey("best_maze")
    val TOTAL_GAMES = intPreferencesKey("total_games")
    val TOTAL_APPLES = intPreferencesKey("total_apples")
  }

  val preferences: Flow<GamePreferences> = context.gameDataStore.data.map { prefs ->
    GamePreferences(
      selectedMode = GameMode.fromId(prefs[Keys.MODE] ?: GameMode.CLASSIC.id),
      selectedSpeed = GameSpeed.fromId(prefs[Keys.SPEED] ?: GameSpeed.NORMAL.id),
      selectedTheme = ArenaTheme.fromId(prefs[Keys.THEME] ?: ArenaTheme.EMERALD.id),
      showDpad = prefs[Keys.SHOW_DPAD] ?: true,
      soundEnabled = prefs[Keys.SOUND] ?: true,
      hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
      showGridLines = prefs[Keys.GRID_LINES] ?: true,
      bestClassic = prefs[Keys.BEST_CLASSIC] ?: 0,
      bestWrap = prefs[Keys.BEST_WRAP] ?: 0,
      bestMaze = prefs[Keys.BEST_MAZE] ?: 0,
      totalGames = prefs[Keys.TOTAL_GAMES] ?: 0,
      totalApples = prefs[Keys.TOTAL_APPLES] ?: 0,
    )
  }

  suspend fun setMode(mode: GameMode) {
    context.gameDataStore.edit { it[Keys.MODE] = mode.id }
  }

  suspend fun setSpeed(speed: GameSpeed) {
    context.gameDataStore.edit { it[Keys.SPEED] = speed.id }
  }

  suspend fun setTheme(theme: ArenaTheme) {
    context.gameDataStore.edit { it[Keys.THEME] = theme.id }
  }

  suspend fun setShowDpad(show: Boolean) {
    context.gameDataStore.edit { it[Keys.SHOW_DPAD] = show }
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.gameDataStore.edit { it[Keys.SOUND] = enabled }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.gameDataStore.edit { it[Keys.HAPTICS] = enabled }
  }

  suspend fun setShowGridLines(show: Boolean) {
    context.gameDataStore.edit { it[Keys.GRID_LINES] = show }
  }

  suspend fun recordGameResult(mode: GameMode, score: Int, applesEaten: Int) {
    context.gameDataStore.edit { prefs ->
      prefs[Keys.TOTAL_GAMES] = (prefs[Keys.TOTAL_GAMES] ?: 0) + 1
      prefs[Keys.TOTAL_APPLES] = (prefs[Keys.TOTAL_APPLES] ?: 0) + applesEaten
      val key = when (mode) {
        GameMode.CLASSIC -> Keys.BEST_CLASSIC
        GameMode.WRAP -> Keys.BEST_WRAP
        GameMode.MAZE -> Keys.BEST_MAZE
      }
      val currentBest = prefs[key] ?: 0
      if (score > currentBest) {
        prefs[key] = score
      }
    }
  }

  suspend fun resetScores() {
    context.gameDataStore.edit { prefs ->
      prefs[Keys.BEST_CLASSIC] = 0
      prefs[Keys.BEST_WRAP] = 0
      prefs[Keys.BEST_MAZE] = 0
      prefs[Keys.TOTAL_GAMES] = 0
      prefs[Keys.TOTAL_APPLES] = 0
    }
  }
}
