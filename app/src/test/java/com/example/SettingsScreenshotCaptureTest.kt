package com.example

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.example.data.model.AppLanguage
import com.example.data.model.BackgroundSettings
import com.example.data.model.CacheStorageStats
import com.example.data.model.HiddenVaultLockState
import com.example.data.model.PlaybackBehaviorSettings
import com.example.data.model.SonvaThemeMode
import com.example.ui.components.AppBackgroundLayer
import com.example.ui.screens.AppearanceLanguageSettingsScreen
import com.example.ui.screens.BackupAboutSettingsScreen
import com.example.ui.screens.LibraryStorageSettingsScreen
import com.example.ui.screens.PlaybackVideoSettingsScreen
import com.example.ui.screens.PrivacySecuritySettingsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.SonvaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsScreenshotCaptureTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun `render settings hub and subpages to png`() {
    val outDir = File("/.aistudio/artifacts/brain/6027a22f-1a3c-4fd7-acb5-1725063f08ae/renders")
    outDir.mkdirs()

    var screenIndex by mutableIntStateOf(0)
    var language by mutableStateOf(AppLanguage.AR)
    var accentArgb by mutableStateOf(0xFFFF9D2EL)

    composeRule.setContent {
      SonvaTheme(
        themeMode = SonvaThemeMode.DARK,
        accentColorArgb = accentArgb,
        language = language,
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .testTag("capture_root"),
        ) {
          AppBackgroundLayer(
            backgroundSettings = BackgroundSettings(),
            themeMode = SonvaThemeMode.DARK,
          )
          when (screenIndex) {
            0 -> SettingsScreen(
              language = language,
              themeMode = SonvaThemeMode.DARK,
              audioCount = 128,
              videoCount = 14,
              vaultLockState = HiddenVaultLockState(isPinConfigured = true, biometricAvailable = true),
              onOpenAppearance = {},
              onOpenLibraryStorage = {},
              onOpenEqualizer = {},
              onOpenPlaybackVideo = {},
              onOpenAura = {},
              onOpenNotificationSettings = {},
              onOpenPrivacySecurity = {},
              onOpenBackupAbout = {},
              onBack = {},
            )
            1 -> AppearanceLanguageSettingsScreen(
              language = language,
              themeMode = SonvaThemeMode.DARK,
              accentColorArgb = accentArgb,
              onSetLanguage = {},
              onSetThemeMode = {},
              onSelectAccentColor = {},
              onOpenBackgroundEditor = {},
              onBack = {},
            )
            2 -> LibraryStorageSettingsScreen(
              audioCount = 128,
              videoCount = 14,
              isRescanning = false,
              minAudioDurationSec = 30,
              cacheStats = CacheStorageStats(albumArtBytes = 1024L * 1024L * 12L),
              onRescanLibrary = {},
              onSetMinAudioDurationSec = {},
              onClearCache = {},
              onBack = {},
            )
            3 -> PlaybackVideoSettingsScreen(
              playbackBehavior = PlaybackBehaviorSettings(),
              onUpdatePlaybackBehavior = {},
              onBack = {},
            )
            4 -> PrivacySecuritySettingsScreen(
              vaultLockState = HiddenVaultLockState(
                isPinConfigured = true,
                biometricAvailable = true,
                biometricEnabled = true,
              ),
              onSetupVaultPin = { true },
              onChangeVaultPin = { _, _ -> com.example.ui.viewmodel.PinChangeResult.Success },
              onToggleVaultBiometric = {},
              onOpenHiddenVault = {},
              onBack = {},
            )
            5 -> BackupAboutSettingsScreen(
              onExportBackupJson = { "{}" },
              onImportBackupJson = { true },
              onBack = {},
            )
          }
        }
      }
    }

    fun capture(name: String) {
      composeRule.waitForIdle()
      val bmp = composeRule.onNodeWithTag("capture_root").captureToImage().asAndroidBitmap()
      FileOutputStream(File(outDir, name)).use { fos ->
        bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
      }
    }

    capture("01_settings_main_ar_dark.png")
    screenIndex = 1; capture("02_appearance_ar_dark.png")
    screenIndex = 2; capture("03_library_ar_dark.png")
    screenIndex = 3; capture("04_playback_ar_dark.png")
    screenIndex = 4; capture("05_privacy_ar_dark.png")
    screenIndex = 5; capture("06_backup_about_ar_dark.png")

    language = AppLanguage.EN
    accentArgb = 0xFF30E3C5L
    screenIndex = 0
    capture("07_settings_main_en_teal_dark.png")
  }
}
