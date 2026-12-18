package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.HiddenVaultLockState
import com.example.data.model.SonvaThemeMode
import com.example.security.HiddenVaultCrypto
import com.example.ui.components.GlassAppBar
import com.example.ui.components.GlassCard
import com.example.ui.components.SonvaOuterGlassFrame
import com.example.ui.components.rememberSonvaBevelGlassStyle
import com.example.ui.components.sonvaActionPillFill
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
      subtitle = strings.yourPersonalPlayer,
      showBack = true,
      onBackClick = onBack,
    )

    SonvaOuterGlassFrame(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .widthIn(max = 640.dp)
        .align(Alignment.CenterHorizontally)
        .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 14.dp)
        .testTag("settings_hub_card"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // 1. Appearance & Language
        SettingsHubEntryCard(
          icon = Icons.Rounded.Palette,
          title = strings.pro.settingsEntryAppearanceTitle,
          subtitle = "$themeLabel • ${language.displayLabel}",
          palette = palette,
          accent = accent,
          testTag = "settings_entry_appearance",
          onClick = onOpenAppearance,
        )

        // 2. Library & Storage
        SettingsHubEntryCard(
          icon = Icons.Rounded.LibraryMusic,
          title = strings.pro.settingsEntryLibraryTitle,
          subtitle = String.format(Locale.getDefault(), strings.pro.settingsLibraryCountsFmt, audioCount, videoCount),
          palette = palette,
          accent = accent,
          testTag = "settings_entry_library",
          onClick = onOpenLibraryStorage,
        )

        // 3. Audio & Sound Effects -> EqualizerRoute (SonvaAudioScreen)
        SettingsHubEntryCard(
          icon = Icons.Rounded.GraphicEq,
          title = strings.pro.settingsEntryAudioTitle,
          subtitle = strings.pro.settingsEqShortcutSubtitle,
          palette = palette,
          accent = accent,
          testTag = "settings_entry_audio",
          onClick = onOpenEqualizer,
        )

        // 4. Playback & Video
        SettingsHubEntryCard(
          icon = Icons.Rounded.PlayCircleOutline,
          title = strings.pro.settingsEntryPlaybackTitle,
          subtitle = strings.pro.settingsEntryPlaybackSubtitle,
          palette = palette,
          accent = accent,
          testTag = "settings_entry_playback",
          onClick = onOpenPlaybackVideo,
        )

        // 5. Aura & Personalization -> AuraRoute (AuraProfileScreen)
        SettingsHubEntryCard(
          icon = Icons.Rounded.AutoAwesome,
          title = strings.pro.settingsEntryAuraTitle,
          subtitle = strings.pro.settingsEntryAuraSubtitle,
          palette = palette,
          accent = accent,
          testTag = "settings_entry_aura",
          onClick = onOpenAura,
        )

        // 6. Notifications -> NotificationsSettingsRoute (NotificationsSettingsScreen)
        SettingsHubEntryCard(
          icon = Icons.Rounded.Notifications,
          title = strings.notificationsTitle,
          subtitle = strings.pro.settingsEntryNotificationsSubtitle,
          palette = palette,
          accent = accent,
          testTag = "settings_entry_notifications",
          onClick = onOpenNotificationSettings,
        )

        // 7. Privacy & Security
        SettingsHubEntryCard(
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

        // 8. Backup & About
        SettingsHubEntryCard(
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
  }
}

@Composable
internal fun SonvaSettingsIconBadge(
  icon: ImageVector,
  accent: Color,
  modifier: Modifier = Modifier,
  boxSize: Dp = 44.dp,
  iconSize: Dp = 20.dp,
  cornerRadius: Dp = 14.dp,
) {
  val glass = LocalSonvaGlass.current
  val bevelStyle = rememberSonvaBevelGlassStyle(glass)
  val badgeFill = sonvaActionPillFill(glass)
  Box(
    modifier = modifier
      .size(boxSize)
      .clip(RoundedCornerShape(cornerRadius))
      .background(badgeFill)
      .background(bevelStyle.bevelBrush)
      .border(1.dp, glass.cardBorder, RoundedCornerShape(cornerRadius)),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = accent,
      modifier = Modifier.size(iconSize),
    )
  }
}

@Composable
internal fun SonvaTrailingChevronBadge(
  palette: SettingsChromePalette,
  modifier: Modifier = Modifier,
) {
  val glass = LocalSonvaGlass.current
  val pillFill = sonvaActionPillFill(glass)
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = pillFill,
    border = BorderStroke(1.dp, glass.cardBorder.copy(alpha = 0.72f)),
    tonalElevation = 0.dp,
    modifier = modifier.size(30.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = palette.textSecondary,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun SettingsHubEntryCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  palette: SettingsChromePalette,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  GlassCard(
    fillColor = palette.cardFill,
    borderColor = palette.border,
    shape = RoundedCornerShape(18.dp),
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 68.dp)
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SonvaSettingsIconBadge(
        icon = icon,
        accent = accent,
        boxSize = 46.dp,
        iconSize = 21.dp,
        cornerRadius = 14.dp,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = palette.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      SonvaTrailingChevronBadge(palette = palette)
    }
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
  val glass = LocalSonvaGlass.current
  val uncheckedTrack = sonvaActionPillFill(glass)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .padding(vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    SonvaSettingsIconBadge(
      icon = icon,
      accent = accent,
      boxSize = 40.dp,
      iconSize = 20.dp,
      cornerRadius = 12.dp,
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
      Spacer(Modifier.height(2.dp))
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = palette.accentOnPrimary,
        checkedTrackColor = accent,
        checkedBorderColor = accent,
        uncheckedThumbColor = palette.textSecondary,
        uncheckedTrackColor = uncheckedTrack,
        uncheckedBorderColor = glass.cardBorder,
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
      .padding(vertical = 6.dp, horizontal = 2.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    SonvaSettingsIconBadge(
      icon = icon,
      accent = accent,
      boxSize = 40.dp,
      iconSize = 20.dp,
      cornerRadius = 12.dp,
    )
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
      Spacer(Modifier.height(2.dp))
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
    }
    Spacer(Modifier.width(8.dp))
    if (isBusy) {
      CircularProgressIndicator(
        color = accent,
        strokeWidth = 2.dp,
        modifier = Modifier.size(18.dp),
      )
    } else {
      SonvaTrailingChevronBadge(palette = palette)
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
