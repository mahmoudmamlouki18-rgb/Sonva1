package com.example

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BackgroundSettings
import com.example.data.model.SonvaThemeMode
import com.example.data.preferences.UserPreferencesRepository
import com.example.playback.EchoNotificationLocalizer
import com.example.playback.ExternalAudioPlaybackMode
import com.example.playback.ExternalAudioPlaybackPrefs
import com.example.playback.ExternalAudioPlaybackRouter
import com.example.playback.ExternalAudioResolver
import com.example.ui.i18n.LocalSonvaStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.LocalSonvaGlass
import com.example.ui.theme.SonvaTheme

/**
 * Lightweight external `ACTION_VIEW` entry Activity for audio files.
 *
 * - When [ExternalAudioPlaybackMode.BACKGROUND_PLAYBACK] is saved: immediately hands off the
 *   intent + URI read grant to [com.example.playback.PlaybackService] and finishes without
 *   rendering any UI or launching [MainActivity].
 * - When [ExternalAudioPlaybackMode.SONVA_PLAYER] is saved: forwards directly to [MainActivity].
 * - When [ExternalAudioPlaybackMode.ALWAYS_ASK] (first use or not remembered): displays only a
 *   small modal choice dialog over a transparent window, keeping the source app visible behind it.
 */
class ExternalAudioActivity : ComponentActivity() {

  private val currentIntentState = mutableStateOf<Intent?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    disableTransitionAnimations(open = true)

    val safeIntent = intent
    if (!ExternalAudioResolver.isExternalAudioIntent(safeIntent)) {
      finishNoAnim()
      return
    }

    ExternalAudioResolver.preserveReadPermissionIfPersistable(this, safeIntent)
    if (handleImmediateModeIfSaved(safeIntent)) {
      return
    }

    currentIntentState.value = safeIntent
    setContent {
      val activeIntent = currentIntentState.value
      val initialLanguage = remember {
        EchoNotificationLocalizer.resolveLanguageImmediate(this@ExternalAudioActivity)
      }
      val repo = remember {
        UserPreferencesRepository.getInstance(applicationContext)
      }
      val language by repo.languageFlow.collectAsStateWithLifecycle(initialValue = initialLanguage)
      val themeMode by repo.themeModeFlow.collectAsStateWithLifecycle(initialValue = SonvaThemeMode.DARK)
      val bgSettings by repo.backgroundSettingsFlow.collectAsStateWithLifecycle(
        initialValue = BackgroundSettings(),
      )
      var trackTitlePreview by remember(activeIntent) { mutableStateOf<String?>(null) }

      LaunchedEffect(activeIntent) {
        trackTitlePreview = ExternalAudioResolver.peekDisplayName(this@ExternalAudioActivity, activeIntent)
      }

      SonvaTheme(
        themeMode = themeMode,
        accentColorArgb = bgSettings.accentColorArgb,
        language = language,
      ) {
        if (activeIntent != null) {
          ExternalAudioModePickerDialog(
            trackDisplayName = trackTitlePreview,
            onChooseSonvaPlayer = { rememberChoice ->
              if (rememberChoice) {
                ExternalAudioPlaybackPrefs.setMode(
                  this@ExternalAudioActivity,
                  ExternalAudioPlaybackMode.SONVA_PLAYER,
                )
              }
              val launched = ExternalAudioPlaybackRouter.dispatchToSonvaPlayer(
                this@ExternalAudioActivity,
                activeIntent,
              )
              if (!launched) {
                Toast.makeText(
                  this@ExternalAudioActivity,
                  stringsFor(language).externalAudioPlaybackFailedMsg,
                  Toast.LENGTH_SHORT,
                ).show()
              }
              finishNoAnim()
            },
            onChooseBackgroundPlayback = { rememberChoice ->
              if (rememberChoice) {
                ExternalAudioPlaybackPrefs.setMode(
                  this@ExternalAudioActivity,
                  ExternalAudioPlaybackMode.BACKGROUND_PLAYBACK,
                )
              }
              val started = ExternalAudioPlaybackRouter.dispatchToPlaybackService(
                this@ExternalAudioActivity,
                activeIntent,
              )
              if (!started) {
                Toast.makeText(
                  this@ExternalAudioActivity,
                  stringsFor(language).externalAudioPlaybackFailedMsg,
                  Toast.LENGTH_SHORT,
                ).show()
              }
              finishNoAnim()
            },
            onDismiss = {
              finishNoAnim()
            },
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (!ExternalAudioResolver.isExternalAudioIntent(intent)) {
      finishNoAnim()
      return
    }
    ExternalAudioResolver.preserveReadPermissionIfPersistable(this, intent)
    if (handleImmediateModeIfSaved(intent)) {
      return
    }
    currentIntentState.value = intent
  }

  private fun handleImmediateModeIfSaved(sourceIntent: Intent): Boolean {
    return when (ExternalAudioPlaybackPrefs.getMode(this)) {
      ExternalAudioPlaybackMode.BACKGROUND_PLAYBACK -> {
        val started = ExternalAudioPlaybackRouter.dispatchToPlaybackService(this, sourceIntent)
        if (!started) {
          val lang = EchoNotificationLocalizer.resolveLanguageImmediate(this)
          Toast.makeText(
            applicationContext,
            stringsFor(lang).externalAudioPlaybackFailedMsg,
            Toast.LENGTH_SHORT,
          ).show()
        }
        finishNoAnim()
        true
      }
      ExternalAudioPlaybackMode.SONVA_PLAYER -> {
        val launched = ExternalAudioPlaybackRouter.dispatchToSonvaPlayer(this, sourceIntent)
        if (!launched) {
          val lang = EchoNotificationLocalizer.resolveLanguageImmediate(this)
          Toast.makeText(
            applicationContext,
            stringsFor(lang).externalAudioPlaybackFailedMsg,
            Toast.LENGTH_SHORT,
          ).show()
        }
        finishNoAnim()
        true
      }
      ExternalAudioPlaybackMode.ALWAYS_ASK -> false
    }
  }

  private fun finishNoAnim() {
    if (!isFinishing) {
      finish()
    }
    disableTransitionAnimations(open = false)
  }

  private fun disableTransitionAnimations(open: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      overrideActivityTransition(
        if (open) OVERRIDE_TRANSITION_OPEN else OVERRIDE_TRANSITION_CLOSE,
        0,
        0,
      )
    } else {
      @Suppress("DEPRECATION")
      overridePendingTransition(0, 0)
    }
  }
}

@Composable
internal fun ExternalAudioModePickerDialog(
  trackDisplayName: String?,
  onChooseSonvaPlayer: (rememberChoice: Boolean) -> Unit,
  onChooseBackgroundPlayback: (rememberChoice: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val strings = LocalSonvaStrings.current
  val glass = LocalSonvaGlass.current
  val accent = MaterialTheme.colorScheme.primary
  var rememberChoice by rememberSaveable { mutableStateOf(false) }

  val containerColor = when (glass.themeMode) {
    SonvaThemeMode.LIGHT -> Color(0xFFFFFFFF)
    SonvaThemeMode.DARK -> Color(0xFF14161D)
    SonvaThemeMode.COLORFUL -> Color(0xFF101725).copy(alpha = 0.96f)
  }
  val optionFill = if (glass.isLight) {
    Color(0xFFF3F6FC)
  } else {
    Color.White.copy(alpha = 0.08f)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      dismissOnBackPress = true,
      dismissOnClickOutside = true,
      usePlatformDefaultWidth = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(26.dp),
      color = containerColor,
      border = BorderStroke(1.dp, glass.cardBorder),
      tonalElevation = 8.dp,
      shadowElevation = 18.dp,
      modifier = Modifier
        .padding(horizontal = 24.dp)
        .fillMaxWidth()
        .widthIn(max = 420.dp)
        .testTag("external_audio_picker_dialog"),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Audiotrack,
              contentDescription = null,
              tint = accent,
              modifier = Modifier.size(22.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.externalAudioPickerTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = glass.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = trackDisplayName?.takeIf { it.isNotBlank() }
                ?: strings.externalAudioPickerSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = glass.textSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        ExternalAudioChoiceRow(
          icon = Icons.Rounded.GraphicEq,
          title = strings.externalAudioOptionSonvaPlayer,
          subtitle = strings.externalAudioOptionSonvaPlayerDesc,
          accent = accent,
          fillColor = optionFill,
          borderColor = glass.cardBorder,
          titleColor = glass.textPrimary,
          subtitleColor = glass.textSecondary,
          testTag = "external_audio_choice_sonva_player",
          onClick = { onChooseSonvaPlayer(rememberChoice) },
        )

        ExternalAudioChoiceRow(
          icon = Icons.Rounded.Headphones,
          title = strings.externalAudioOptionBackground,
          subtitle = strings.externalAudioOptionBackgroundDesc,
          accent = accent,
          fillColor = optionFill,
          borderColor = glass.cardBorder,
          titleColor = glass.textPrimary,
          subtitleColor = glass.textSecondary,
          testTag = "external_audio_choice_background",
          onClick = { onChooseBackgroundPlayback(rememberChoice) },
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .toggleable(
                value = rememberChoice,
                role = Role.Checkbox,
                onValueChange = { rememberChoice = it },
              )
              .padding(horizontal = 4.dp)
              .testTag("external_audio_remember_checkbox"),
          ) {
            Checkbox(
              checked = rememberChoice,
              onCheckedChange = null,
              colors = CheckboxDefaults.colors(
                checkedColor = accent,
                uncheckedColor = glass.textMuted,
                checkmarkColor = MaterialTheme.colorScheme.onPrimary,
              ),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = strings.externalAudioRememberChoice,
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          TextButton(
            onClick = onDismiss,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("external_audio_picker_cancel"),
          ) {
            Text(
              text = strings.cancel,
              color = glass.textSecondary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExternalAudioChoiceRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accent: Color,
  fillColor: Color,
  borderColor: Color,
  titleColor: Color,
  subtitleColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = fillColor,
    border = BorderStroke(1.dp, borderColor),
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 60.dp)
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(20.dp),
        )
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = titleColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = subtitleColor,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
