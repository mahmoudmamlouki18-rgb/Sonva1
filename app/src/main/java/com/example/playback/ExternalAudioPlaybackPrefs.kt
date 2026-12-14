package com.example.playback

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ExternalAudioPlaybackMode(val wireName: String) {
  ALWAYS_ASK("always_ask"),
  SONVA_PLAYER("sonva_player"),
  BACKGROUND_PLAYBACK("background_playback");

  companion object {
    fun fromWireName(raw: String?): ExternalAudioPlaybackMode =
      entries.firstOrNull { it.wireName == raw } ?: ALWAYS_ASK
  }
}

/**
 * Synchronous preference store for external `ACTION_VIEW` audio launch mode.
 * Backed by SharedPreferences so `ExternalAudioActivity` can route saved
 * `BACKGROUND_PLAYBACK` launches immediately without blocking on DataStore or
 * inflating `MainActivity`.
 */
object ExternalAudioPlaybackPrefs {

  private const val PREFS_NAME = "sonva_external_audio_prefs_v1"
  private const val KEY_MODE = "external_audio_playback_mode"

  private val _modeFlow = MutableStateFlow(ExternalAudioPlaybackMode.ALWAYS_ASK)
  val modeFlow: StateFlow<ExternalAudioPlaybackMode> = _modeFlow.asStateFlow()

  @Volatile
  private var hydrated = false

  fun getMode(context: Context): ExternalAudioPlaybackMode {
    val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val resolved = ExternalAudioPlaybackMode.fromWireName(sp.getString(KEY_MODE, null))
    hydrated = true
    if (_modeFlow.value != resolved) {
      _modeFlow.value = resolved
    }
    return resolved
  }

  fun setMode(context: Context, mode: ExternalAudioPlaybackMode) {
    val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    sp.edit().putString(KEY_MODE, mode.wireName).commit()
    hydrated = true
    _modeFlow.value = mode
  }

  fun clearMode(context: Context) {
    setMode(context, ExternalAudioPlaybackMode.ALWAYS_ASK)
  }

  fun observeMode(context: Context): StateFlow<ExternalAudioPlaybackMode> {
    if (!hydrated) {
      getMode(context)
    }
    return modeFlow
  }

  internal fun resetForTesting(context: Context? = null) {
    context?.applicationContext
      ?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      ?.edit()
      ?.clear()
      ?.commit()
    hydrated = false
    _modeFlow.value = ExternalAudioPlaybackMode.ALWAYS_ASK
  }
}
