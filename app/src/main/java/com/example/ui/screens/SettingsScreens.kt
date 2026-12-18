package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.HiddenVaultLockState
import com.example.data.model.SonvaThemeMode
import com.example.security.HiddenVaultCrypto
import com.example.ui.components.GlassAppBar
import com.example.ui.components.GlassCard
import com.example.ui.i18n.LocalSonvaStrings
import com.example.ui.theme.LocalSonvaGlass
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun SettingsScreen(
  language: AppLanguage,
  themeMode: SonvaThemeMode,
  audioCount: Int = 0,
  videoCount: Int = 0,
  vaultLockState: HiddenVaultLockState = HiddenVaultLockState(),
  onOpenAppearance: () -> Unit,
  onOpenLibraryStorage: () -> Unit,
  onOpenEqualizer: () -> Unit,
  onOpenPlaybackVideo: () -> Unit,
  onOpenAura: () -> Unit,
  onOpenNotificationSettings: () -> Unit,
  onOpenPrivacySecurity: () -> Unit,
  onOpenBackupAbout: () -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalSonvaStrings.current
  val glass = LocalSonvaGlass.current
  val accent = MaterialTheme.colorScheme.primary
  val palette = remember(glass.themeMode, accent) { resolveSettingsChromePalette(glass, accent) }

  val themeLabel = when (themeMode) {
    SonvaThemeMode.DARK -> strings.themeDark
    SonvaThemeMode.LIGHT -> strings.themeLight
    SonvaThemeMode.COLORFUL -> strings.themeColorfulShort
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .navigationBarsPadding(),
  ) {
    GlassAppBar(
      title = strings.settings,
      showBack = true,
      onBackClick = onBack,
    )

    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .padding(horizontal = 14.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Spacer(Modifier.height(2.dp))

      GlassCard(
        fillColor = palette.cardFill,
        borderColor = palette.border,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("settings_hub_card"),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          // 1. Appearance & Language
          SettingsHubEntryRow(
            icon = Icons.Rounded.Palette,
            title = strings.pro.settingsEntryAppearanceTitle,
            subtitle = "$themeLabel • ${language.displayLabel}",
            palette = palette,
            accent = accent,
            testTag = "settings_entry_appearance",
            onClick = onOpenAppearance,
          )
          HorizontalDivider(color = palette.border.copy(alpha = 0.5f))

          // 2. Library & Storage
          SettingsHubEntryRow(
            icon = Icons.Rounded.LibraryMusic,
            title = strings.pro.settingsEntryLibraryTitle,
            subtitle = String.format(Locale.getDefault(), strings.pro.settingsLibraryCountsFmt, audioCount, videoCount),
            palette = palette,
            accent = accent,
            testTag = "settings_entry_library",
            onClick = onOpenLibraryStorage,
          )
          HorizontalDivider(color = palette.border.copy(alpha = 0.5f))

          // 3. Audio & Sound Effects -> EqualizerRoute (SonvaAudioScreen)
          SettingsHubEntryRow(
            icon = Icons.Rounded.GraphicEq,
            title = strings.pro.settingsEntryAudioTitle,
            subtitle = strings.pro.settingsEqShortcutSubtitle,
            palette = palette,
            accent = accent,
            testTag = "settings_entry_audio",
            onClick = onOpenEqualizer,
          )
          HorizontalDivider(color = palette.border.copy(alpha = 0.5f))

          // 4. Playback & Video
          SettingsHubEntryRow(
            icon = Icons.Rounded.PlayCircleOutline,
            title = strings.pro.settingsEntryPlaybackTitle,
            subtitle = strings.pro.settingsEntryPlaybackSubtitle,
            palette = palette,
            accent = accent,
            testTag = "settings_entry_playback",
            onClick = onOpenPlaybackVideo,
          )
          HorizontalDivider(color = palette.border.copy(alpha = 0.5f))

          // 5. Aura & Personalization -> AuraRoute (AuraProfileScreen)
          SettingsHubEntryRow(
            icon = Icons.Rounded.AutoAwesome,
            title = strings.pro.settingsEntryAuraTitle,
            subtitle = strings.pro.settingsEntryAuraSubtitle,
            palette = palette,
            accent = accent,
            testTag = "settings_entry_aura",
            onClick = onOpenAura,
          )
          HorizontalDivider(color = palette.border.copy(alpha = 0.5f))

          // 6. Notifications -> NotificationsSettingsRoute (NotificationsSettingsScreen)
          SettingsHubEntryRow(
            icon = Icons.Rounded.Notifications,
            title = strings.notificationsTitle,
            subtitle = strings.pro.settingsEntryNotificationsSubtitle,
            palette = palette,
            accent = accent,
            testTag = "settings_entry_notifications",
            onClick = onOpenNotificationSettings,
          )
          HorizontalDivider(color = palette.border.copy(alpha = 0.5f))

          // 7. Privacy & Security
          SettingsHubEntryRow(
            icon = Icons.Rounded.Lock,
            title = strings.pro.settingsEntryPrivacyTitle,
            subtitle = if (vaultLockState.isPinConfigured) {
              strings.pro.settingsVaultStatusConfigured
            } else {
              strings.pro.settingsVaultStatusUnset
            },
            palette = palette,
            accent = accent,
            testTag = "settings_entry_privacy",
            onClick = onOpenPrivacySecurity,
          )
          HorizontalDivider(color = palette.border.copy(alpha = 0.5f))

          // 8. Backup & About
          SettingsHubEntryRow(
            icon = Icons.Rounded.Backup,
            title = strings.pro.settingsEntryBackupAboutTitle,
            subtitle = String.format(
              Locale.getDefault(),
              strings.pro.settingsAboutVersionFmt,
              BuildConfig.VERSION_NAME,
              BuildConfig.VERSION_CODE,
            ),
            palette = palette,
            accent = accent,
            testTag = "settings_entry_backup_about",
            onClick = onOpenBackupAbout,
          )
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun SettingsHubEntryRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  palette: SettingsChromePalette,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 56.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 8.dp, vertical = 10.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(accent.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(22.dp),
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = palette.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = palette.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = palette.textSecondary,
    )
  }
}

@Composable
internal fun SettingsSectionLabel(title: String, color: Color) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    fontWeight = FontWeight.Bold,
    color = color,
    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
  )
}

@Composable
internal fun SettingsSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  palette: SettingsChromePalette,
  accent: Color,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .padding(vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = palette.accentOnPrimary,
        checkedTrackColor = accent,
      ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
internal fun SettingsRowItem(
  icon: ImageVector,
  title: String,
  subtitle: String,
  palette: SettingsChromePalette,
  testTag: String,
  isBusy: Boolean = false,
  onClick: () -> Unit,
) {
  val accent = MaterialTheme.colorScheme.primary
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(enabled = !isBusy, onClick = onClick)
      .padding(vertical = 8.dp, horizontal = 4.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
    }
    if (isBusy) {
      CircularProgressIndicator(
        color = accent,
        strokeWidth = 2.dp,
        modifier = Modifier.size(18.dp),
      )
    } else {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = palette.textSecondary,
      )
    }
  }
}

@Composable
internal fun SetupVaultPinDialog(
  palette: SettingsChromePalette,
  accent: Color,
  onDismiss: () -> Unit,
  onConfirmPin: suspend (String) -> Boolean,
) {
  val strings = LocalSonvaStrings.current
  val scope = rememberCoroutineScope()
  var newPin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }
  var busy by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.dialogSurface,
    titleContentColor = palette.textPrimary,
    textContentColor = palette.textSecondary,
    modifier = Modifier.testTag("settings_setup_pin_dialog"),
    title = { Text(strings.vaultSetupTitle, fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(strings.vaultSetupSubtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        OutlinedTextField(
          value = newPin,
          onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) newPin = it },
          label = { Text(strings.vaultNewPinLabel) },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          modifier = Modifier.fillMaxWidth().testTag("settings_setup_pin_input"),
        )
        OutlinedTextField(
          value = confirmPin,
          onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) confirmPin = it },
          label = { Text(strings.vaultConfirmNewPinLabel) },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          modifier = Modifier.fillMaxWidth().testTag("settings_setup_pin_confirm"),
        )
        if (errorMsg != null) {
          Text(errorMsg.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      TextButton(
        enabled = !busy,
        onClick = {
          if (!HiddenVaultCrypto.isValidPinFormat(newPin)) {
            errorMsg = strings.vaultSetupSubtitle
            return@TextButton
          }
          if (newPin != confirmPin) {
            errorMsg = strings.vaultPinMismatch
            return@TextButton
          }
          busy = true
          scope.launch {
            val ok = onConfirmPin(newPin)
            busy = false
            if (!ok) errorMsg = strings.vaultKeystoreCorruptedTitle
          }
        },
        modifier = Modifier.heightIn(min = 48.dp).testTag("settings_setup_pin_save"),
      ) {
        Text(strings.save, color = accent, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
        Text(strings.cancel, color = palette.textSecondary)
      }
    },
  )
}
