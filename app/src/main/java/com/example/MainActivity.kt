package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.SnakeViewModel
import com.example.ui.SnakeGameScreen
import com.example.ui.theme.SerpentTheme
import com.example.ui.theme.toPalette

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: SnakeViewModel = viewModel()
      val prefs by viewModel.preferences.collectAsStateWithLifecycle()
      val isLightTheme = prefs.selectedTheme.toPalette().isLight

      LaunchedEffect(isLightTheme) {
        enableEdgeToEdge(
          statusBarStyle = if (isLightTheme) {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
          } else {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
          },
          navigationBarStyle = if (isLightTheme) {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
          } else {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
          },
        )
      }

      SerpentTheme(arenaTheme = prefs.selectedTheme) {
        SnakeGameScreen(viewModel = viewModel)
      }
    }
  }
}
