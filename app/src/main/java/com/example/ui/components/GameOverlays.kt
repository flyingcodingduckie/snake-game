package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CrashReason
import com.example.game.GameMode
import com.example.game.GamePhase
import com.example.game.GameSpeed
import com.example.ui.theme.LocalArenaPalette
import com.example.ui.theme.MonoFontFamily

@Composable
fun MenuOverlay(
  visible: Boolean,
  selectedMode: GameMode,
  selectedSpeed: GameSpeed,
  bestForMode: Int,
  onSelectMode: (GameMode) -> Unit,
  onSelectSpeed: (GameSpeed) -> Unit,
  onPlay: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalArenaPalette.current

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.72f)),
    exit = fadeOut() + scaleOut(targetScale = 0.96f),
    modifier = modifier,
  ) {
    Surface(
      color = palette.surface.copy(alpha = 0.95f),
      shape = RoundedCornerShape(26.dp),
      border = BorderStroke(1.5.dp, palette.outline),
      tonalElevation = 8.dp,
      modifier = Modifier
        .widthIn(max = 360.dp)
        .fillMaxWidth()
        .padding(16.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Atmospheric generated hero banner
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
        ) {
          Image(
            painter = painterResource(R.drawable.img_snake_banner_1798061327073),
            contentDescription = stringResource(R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    Color.Transparent,
                    palette.surface.copy(alpha = 0.92f),
                  ),
                ),
              ),
          )
          Column(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.displaySmall,
              color = if (palette.isLight) palette.onSurface else Color.White,
            )
            Text(
              text = stringResource(R.string.tagline),
              style = MaterialTheme.typography.bodyMedium,
              color = if (palette.isLight) palette.onSurfaceMuted else Color(0xFFCFE6DC),
            )
          }
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Quick Mode Pills
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GameMode.entries.forEach { mode ->
              val selected = mode == selectedMode
              Surface(
                color = if (selected) palette.accent.copy(alpha = 0.18f) else palette.appBackground.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                  width = if (selected) 1.5.dp else 1.dp,
                  color = if (selected) palette.accent else palette.outline,
                ),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onSelectMode(mode) }
                  .testTag("menu_mode_${mode.id}"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = stringResource(mode.labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) palette.accent else palette.onSurface,
                    maxLines = 1,
                  )
                }
              }
            }
          }

          // Quick Speed Pills
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GameSpeed.entries.forEach { speed ->
              val selected = speed == selectedSpeed
              Surface(
                color = if (selected) palette.surfaceVariant else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (selected) palette.accent else palette.outline.copy(alpha = 0.7f)),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onSelectSpeed(speed) }
                  .testTag("menu_speed_${speed.id}"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = stringResource(speed.labelRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) palette.accent else palette.onSurfaceMuted,
                    maxLines = 1,
                  )
                }
              }
            }
          }

          if (bestForMode > 0) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = stringResource(R.string.cd_trophy),
                tint = palette.bonusFruit,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "${stringResource(R.string.best_label)}  $bestForMode",
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = palette.onSurfaceMuted,
              )
            }
          }

          Button(
            onClick = onPlay,
            colors = ButtonDefaults.buttonColors(
              containerColor = palette.accent,
              contentColor = palette.onAccent,
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp)
              .testTag("play_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
              text = stringResource(R.string.play),
              style = MaterialTheme.typography.titleMedium,
            )
          }

          TextButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("menu_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Settings,
              contentDescription = null,
              tint = palette.onSurfaceMuted,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
              text = stringResource(R.string.settings),
              color = palette.onSurfaceMuted,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
fun PauseOverlay(
  visible: Boolean,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onMenu: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalArenaPalette.current

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + scaleIn(initialScale = 0.92f),
    exit = fadeOut() + scaleOut(targetScale = 0.95f),
    modifier = modifier,
  ) {
    Surface(
      color = palette.surface.copy(alpha = 0.95f),
      shape = RoundedCornerShape(24.dp),
      border = BorderStroke(1.5.dp, palette.outline),
      modifier = Modifier
        .widthIn(max = 300.dp)
        .fillMaxWidth()
        .padding(16.dp),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.paused),
          style = MaterialTheme.typography.headlineMedium,
          color = palette.onSurface,
        )
        Button(
          onClick = onResume,
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.accent,
            contentColor = palette.onAccent,
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("resume_button"),
        ) {
          Icon(Icons.Rounded.PlayArrow, contentDescription = null)
          Spacer(modifier = Modifier.size(6.dp))
          Text(stringResource(R.string.resume), style = MaterialTheme.typography.titleMedium)
        }
        OutlinedButton(
          onClick = onRestart,
          border = BorderStroke(1.dp, palette.outline),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("pause_restart_button"),
        ) {
          Icon(Icons.Rounded.Replay, contentDescription = null, tint = palette.onSurface)
          Spacer(modifier = Modifier.size(6.dp))
          Text(stringResource(R.string.restart), color = palette.onSurface)
        }
        TextButton(
          onClick = onMenu,
          modifier = Modifier.testTag("pause_menu_button"),
        ) {
          Icon(Icons.Rounded.Home, contentDescription = null, tint = palette.onSurfaceMuted)
          Spacer(modifier = Modifier.size(6.dp))
          Text(stringResource(R.string.home), color = palette.onSurfaceMuted)
        }
      }
    }
  }
}

@Composable
fun GameOverOverlay(
  visible: Boolean,
  score: Int,
  bestScore: Int,
  isNewBest: Boolean,
  applesEaten: Int,
  crashReason: CrashReason?,
  onPlayAgain: () -> Unit,
  onMenu: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalArenaPalette.current

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = 0.65f)),
    exit = fadeOut() + scaleOut(targetScale = 0.94f),
    modifier = modifier,
  ) {
    Surface(
      color = palette.surface.copy(alpha = 0.96f),
      shape = RoundedCornerShape(26.dp),
      border = BorderStroke(1.5.dp, if (isNewBest) palette.bonusFruit else palette.outline),
      modifier = Modifier
        .widthIn(max = 320.dp)
        .fillMaxWidth()
        .padding(16.dp),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (isNewBest) {
          Surface(
            color = palette.bonusFruit.copy(alpha = 0.2f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, palette.bonusFruit),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = palette.bonusFruit,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(R.string.new_best).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = palette.bonusFruit,
              )
            }
          }
        }

        Text(
          text = stringResource(R.string.game_over),
          style = MaterialTheme.typography.headlineMedium,
          color = palette.onSurface,
        )

        crashReason?.let {
          Text(
            text = stringResource(it.labelRes),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurfaceMuted,
            textAlign = TextAlign.Center,
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color = palette.appBackground.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.outline),
            modifier = Modifier.weight(1f),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(R.string.score_label),
                style = MaterialTheme.typography.labelSmall,
                color = palette.onSurfaceMuted,
              )
              Text(
                text = score.toString(),
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = palette.accent,
              )
            }
          }
          Surface(
            color = palette.appBackground.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.outline),
            modifier = Modifier.weight(1f),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(R.string.best_label),
                style = MaterialTheme.typography.labelSmall,
                color = palette.onSurfaceMuted,
              )
              Text(
                text = maxOf(score, bestScore).toString(),
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = if (isNewBest) palette.bonusFruit else palette.onSurface,
              )
            }
          }
        }

        Text(
          text = "$applesEaten ${stringResource(R.string.stat_apples).lowercase()}",
          style = MaterialTheme.typography.labelMedium,
          color = palette.onSurfaceMuted,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Button(
          onClick = onPlayAgain,
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.accent,
            contentColor = palette.onAccent,
          ),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("play_again_button"),
        ) {
          Icon(Icons.Rounded.Replay, contentDescription = null)
          Spacer(modifier = Modifier.size(6.dp))
          Text(stringResource(R.string.play_again), style = MaterialTheme.typography.titleMedium)
        }

        TextButton(
          onClick = onMenu,
          modifier = Modifier.testTag("game_over_menu_button"),
        ) {
          Icon(Icons.Rounded.Home, contentDescription = null, tint = palette.onSurfaceMuted)
          Spacer(modifier = Modifier.size(6.dp))
          Text(stringResource(R.string.home), color = palette.onSurfaceMuted)
        }
      }
    }
  }
}

fun GamePhase.showsOverlayDim(): Boolean = this != GamePhase.PLAYING
