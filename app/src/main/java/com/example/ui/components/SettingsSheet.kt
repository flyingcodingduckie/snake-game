package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GamePreferences
import com.example.game.GameMode
import com.example.game.GameSpeed
import com.example.ui.theme.ArenaTheme
import com.example.ui.theme.LocalArenaPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.toPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
  prefs: GamePreferences,
  onSelectMode: (GameMode) -> Unit,
  onSelectSpeed: (GameSpeed) -> Unit,
  onSelectTheme: (ArenaTheme) -> Unit,
  onToggleDpad: (Boolean) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onToggleHaptics: (Boolean) -> Unit,
  onToggleGridLines: (Boolean) -> Unit,
  onResetScores: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalArenaPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.surface,
    contentColor = palette.onSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .navigationBarsPadding()
        .padding(bottom = 20.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.settings),
          style = MaterialTheme.typography.headlineMedium,
          color = palette.onSurface,
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = palette.onSurfaceMuted,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Mode Picker
      SectionHeader(stringResource(R.string.setting_mode))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GameMode.entries.forEach { mode ->
          val selected = prefs.selectedMode == mode
          SelectableChipCard(
            title = stringResource(mode.labelRes),
            subtitle = stringResource(mode.descRes),
            selected = selected,
            onClick = { onSelectMode(mode) },
            modifier = Modifier.weight(1f).testTag("settings_mode_${mode.id}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Pace / Speed Picker
      SectionHeader(stringResource(R.string.setting_speed))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GameSpeed.entries.forEach { speed ->
          val selected = prefs.selectedSpeed == speed
          SelectableChipCard(
            title = stringResource(speed.labelRes),
            subtitle = if (speed.scoreMultiplier > 1) "${speed.scoreMultiplier}× pts" else "1× pts",
            selected = selected,
            onClick = { onSelectSpeed(speed) },
            modifier = Modifier.weight(1f).testTag("settings_speed_${speed.id}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Theme Swatch Picker
      SectionHeader(stringResource(R.string.setting_theme))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ArenaTheme.entries.forEach { theme ->
          val swatch = theme.toPalette()
          val selected = prefs.selectedTheme == theme
          val label = when (theme) {
            ArenaTheme.EMERALD -> stringResource(R.string.theme_emerald)
            ArenaTheme.RETRO -> stringResource(R.string.theme_retro)
            ArenaTheme.SUNSET -> stringResource(R.string.theme_sunset)
          }
          Surface(
            color = if (selected) palette.surfaceVariant else palette.appBackground.copy(alpha = 0.45f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) palette.accent else palette.outline),
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .clickable { onSelectTheme(theme) }
              .testTag("theme_${theme.id}"),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(16.dp).clip(CircleShape).background(swatch.boardBackground))
                Box(Modifier.size(16.dp).clip(CircleShape).background(swatch.snakeHead))
                Box(Modifier.size(16.dp).clip(CircleShape).background(swatch.apple))
              }
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) palette.accent else palette.onSurface,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
      HorizontalDivider(color = palette.outline.copy(alpha = 0.6f))
      Spacer(modifier = Modifier.height(8.dp))

      // Gameplay toggles
      SettingToggleRow(
        icon = Icons.Rounded.Gamepad,
        title = stringResource(R.string.setting_dpad),
        subtitle = stringResource(R.string.setting_dpad_desc),
        checked = prefs.showDpad,
        onCheckedChange = onToggleDpad,
        testTag = "toggle_dpad",
      )
      SettingToggleRow(
        icon = Icons.Rounded.VolumeUp,
        title = stringResource(R.string.setting_sound),
        subtitle = stringResource(R.string.setting_sound_desc),
        checked = prefs.soundEnabled,
        onCheckedChange = onToggleSound,
        testTag = "toggle_sound",
      )
      SettingToggleRow(
        icon = Icons.Rounded.Vibration,
        title = stringResource(R.string.setting_haptics),
        subtitle = stringResource(R.string.setting_haptics_desc),
        checked = prefs.hapticsEnabled,
        onCheckedChange = onToggleHaptics,
        testTag = "toggle_haptics",
      )
      SettingToggleRow(
        icon = Icons.Rounded.GridOn,
        title = stringResource(R.string.setting_grid),
        subtitle = stringResource(R.string.setting_grid_desc),
        checked = prefs.showGridLines,
        onCheckedChange = onToggleGridLines,
        testTag = "toggle_grid",
      )

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = palette.outline.copy(alpha = 0.6f))
      Spacer(modifier = Modifier.height(14.dp))

      // Lifetime Stats
      SectionHeader(stringResource(R.string.setting_stats))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatBox(stringResource(R.string.stat_games), prefs.totalGames.toString(), Modifier.weight(1f))
        StatBox(stringResource(R.string.stat_apples), prefs.totalApples.toString(), Modifier.weight(1f))
        StatBox(stringResource(R.string.stat_top), prefs.overallBest.toString(), Modifier.weight(1f))
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (prefs.totalGames > 0 || prefs.overallBest > 0) {
        TextButton(
          onClick = onResetScores,
          modifier = Modifier.align(Alignment.CenterHorizontally).testTag("reset_scores_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = null,
            tint = palette.danger,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text(
            text = stringResource(R.string.reset_scores),
            color = palette.danger,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun SectionHeader(title: String) {
  val palette = LocalArenaPalette.current
  Text(
    text = title.uppercase(),
    style = MaterialTheme.typography.labelMedium,
    color = palette.onSurfaceMuted,
    modifier = Modifier.padding(bottom = 8.dp),
  )
}

@Composable
private fun SelectableChipCard(
  title: String,
  subtitle: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalArenaPalette.current
  Surface(
    color = if (selected) palette.accent.copy(alpha = 0.16f) else palette.appBackground.copy(alpha = 0.45f),
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) palette.accent else palette.outline),
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) palette.accent else palette.onSurface,
        maxLines = 1,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = palette.onSurfaceMuted,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SettingToggleRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  val palette = LocalArenaPalette.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable { onCheckedChange(!checked) }
      .padding(vertical = 8.dp, horizontal = 4.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.weight(1f),
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(palette.surfaceVariant),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = palette.accent,
          modifier = Modifier.size(20.dp),
        )
      }
      Column {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
        Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceMuted)
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = palette.onAccent,
        checkedTrackColor = palette.accent,
        uncheckedThumbColor = palette.onSurfaceMuted,
        uncheckedTrackColor = palette.surfaceVariant,
        uncheckedBorderColor = palette.outline,
      ),
    )
  }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
  val palette = LocalArenaPalette.current
  Surface(
    color = palette.appBackground.copy(alpha = 0.5f),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, palette.outline),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleLarge,
        color = palette.accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = palette.onSurfaceMuted,
      )
    }
  }
}
