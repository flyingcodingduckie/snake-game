package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.Direction
import com.example.game.GameMode
import com.example.game.GamePhase
import com.example.ui.theme.LocalArenaPalette
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay

@Composable
fun GameHudBar(
  score: Int,
  bestScore: Int,
  snakeLength: Int,
  mode: GameMode,
  phase: GamePhase,
  soundEnabled: Boolean,
  onTogglePause: () -> Unit,
  onToggleSound: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalArenaPalette.current

  // Subtle score pop animation whenever score increases
  var popped by remember { mutableStateOf(false) }
  LaunchedEffect(score) {
    if (score > 0) {
      popped = true
      delay(120L)
      popped = false
    }
  }
  val scoreScale by animateFloatAsState(
    targetValue = if (popped) 1.16f else 1f,
    animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
    label = "scoreScale",
  )

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.titleLarge,
          color = palette.onSurface,
        )
        Surface(
          color = palette.surfaceVariant,
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, palette.outline),
        ) {
          Text(
            text = stringResource(mode.labelRes).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = palette.accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onToggleSound,
          modifier = Modifier.testTag("sound_toggle_button"),
        ) {
          Icon(
            imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
            contentDescription = stringResource(R.string.cd_sound_toggle),
            tint = if (soundEnabled) palette.onSurface else palette.onSurfaceMuted,
          )
        }
        if (phase == GamePhase.PLAYING || phase == GamePhase.PAUSED) {
          IconButton(
            onClick = onTogglePause,
            modifier = Modifier.testTag("pause_button"),
          ) {
            Icon(
              imageVector = if (phase == GamePhase.PAUSED) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
              contentDescription = stringResource(
                if (phase == GamePhase.PAUSED) R.string.cd_resume else R.string.cd_pause,
              ),
              tint = palette.onSurface,
            )
          }
        }
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.testTag("settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.cd_settings),
            tint = palette.onSurface,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      HudStatPill(
        label = stringResource(R.string.score_label),
        value = score.toString(),
        valueColor = palette.accent,
        modifier = Modifier.weight(1.2f).scale(scoreScale),
        testTag = "score_value",
      )
      HudStatPill(
        label = stringResource(R.string.best_label),
        value = bestScore.toString(),
        icon = Icons.Rounded.EmojiEvents,
        iconTint = palette.bonusFruit,
        valueColor = palette.onSurface,
        modifier = Modifier.weight(1f),
        testTag = "best_score_value",
      )
      HudStatPill(
        label = stringResource(R.string.length_label),
        value = snakeLength.toString(),
        icon = Icons.Rounded.Straighten,
        iconTint = palette.onSurfaceMuted,
        valueColor = palette.onSurface,
        modifier = Modifier.weight(0.9f),
        testTag = "length_value",
      )
    }
  }
}

@Composable
private fun HudStatPill(
  label: String,
  value: String,
  valueColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  iconTint: androidx.compose.ui.graphics.Color = valueColor,
  testTag: String = "",
) {
  val palette = LocalArenaPalette.current
  Surface(
    color = palette.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, palette.outline),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.Start,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(12.dp),
          )
        }
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = palette.onSurfaceMuted,
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        color = valueColor,
        modifier = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier,
      )
    }
  }
}

@Composable
fun ArcadeDPad(
  onDirection: (Direction) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalArenaPalette.current

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    DPadButton(
      icon = Icons.Rounded.KeyboardArrowUp,
      contentDescription = stringResource(R.string.cd_move_up),
      onClick = { onDirection(Direction.UP) },
      testTag = "dpad_up",
    )
    Row(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      DPadButton(
        icon = Icons.Rounded.KeyboardArrowLeft,
        contentDescription = stringResource(R.string.cd_move_left),
        onClick = { onDirection(Direction.LEFT) },
        testTag = "dpad_left",
      )
      Box(
        modifier = Modifier
          .size(60.dp)
          .clip(CircleShape)
          .background(palette.surface.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(palette.outline),
        )
      }
      DPadButton(
        icon = Icons.Rounded.KeyboardArrowRight,
        contentDescription = stringResource(R.string.cd_move_right),
        onClick = { onDirection(Direction.RIGHT) },
        testTag = "dpad_right",
      )
    }
    DPadButton(
      icon = Icons.Rounded.KeyboardArrowDown,
      contentDescription = stringResource(R.string.cd_move_down),
      onClick = { onDirection(Direction.DOWN) },
      testTag = "dpad_down",
    )
  }
}

@Composable
private fun DPadButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  testTag: String,
) {
  val palette = LocalArenaPalette.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.9f else 1f,
    animationSpec = spring(stiffness = 700f),
    label = "dpadPress",
  )

  Surface(
    color = if (isPressed) palette.accent else palette.surfaceVariant,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.5.dp, if (isPressed) palette.accent else palette.outline),
    tonalElevation = if (isPressed) 0.dp else 4.dp,
    modifier = Modifier
      .size(62.dp)
      .scale(scale)
      .clip(RoundedCornerShape(18.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        onClick = onClick,
      )
      .testTag(testTag),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (isPressed) palette.onAccent else palette.onSurface,
        modifier = Modifier.size(32.dp),
      )
    }
  }
}
