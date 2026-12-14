package com.example.playback

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.MainActivity
import java.util.concurrent.atomic.AtomicLong

/**
 * Coordinates external audio intent handoff between [com.example.ExternalAudioActivity],
 * [PlaybackService] (direct Background Playback), and [MainActivity] (SONVA Player).
 * Always preserves `FLAG_GRANT_READ_URI_PERMISSION` via both `data` and `clipData`.
 */
object ExternalAudioPlaybackRouter {

  const val ACTION_PLAY_EXTERNAL_AUDIO = "com.example.action.PLAY_EXTERNAL_AUDIO"
  const val EXTRA_EXTERNAL_REQUEST_ID = "com.example.extra.EXTERNAL_REQUEST_ID"
  const val EXTRA_ROUTED_FROM_EXTERNAL_PICKER = "com.example.extra.ROUTED_FROM_EXTERNAL_PICKER"

  private val requestSeq = AtomicLong(0L)

  fun nextRequestId(): Long = requestSeq.incrementAndGet()

  fun buildPlaybackServiceIntent(
    context: Context,
    sourceIntent: Intent,
    requestId: Long = nextRequestId(),
  ): Intent? {
    val uri = ExternalAudioResolver.extractUri(sourceIntent) ?: return null
    val appCtx = context.applicationContext
    return Intent(appCtx, PlaybackService::class.java).apply {
      action = ACTION_PLAY_EXTERNAL_AUDIO
      setDataAndType(uri, sourceIntent.type)
      clipData = sourceIntent.clipData ?: ClipData.newRawUri("external_audio", uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      putExtra(EXTRA_EXTERNAL_REQUEST_ID, requestId)
    }
  }

  fun dispatchToPlaybackService(
    context: Context,
    sourceIntent: Intent,
  ): Boolean {
    ExternalAudioResolver.preserveReadPermissionIfPersistable(context, sourceIntent)
    val serviceIntent = buildPlaybackServiceIntent(context, sourceIntent) ?: return false
    return runCatching {
      ContextCompat.startForegroundService(context.applicationContext, serviceIntent)
      true
    }.getOrDefault(false)
  }

  fun buildSonvaPlayerIntent(
    context: Context,
    sourceIntent: Intent,
    requestId: Long = nextRequestId(),
  ): Intent? {
    val uri = ExternalAudioResolver.extractUri(sourceIntent) ?: return null
    val appCtx = context.applicationContext
    return Intent(appCtx, MainActivity::class.java).apply {
      action = Intent.ACTION_VIEW
      setDataAndType(uri, sourceIntent.type)
      clipData = sourceIntent.clipData ?: ClipData.newRawUri("external_audio", uri)
      addFlags(
        Intent.FLAG_GRANT_READ_URI_PERMISSION or
          Intent.FLAG_ACTIVITY_NEW_TASK or
          Intent.FLAG_ACTIVITY_SINGLE_TOP or
          Intent.FLAG_ACTIVITY_CLEAR_TOP,
      )
      putExtra(EXTRA_EXTERNAL_REQUEST_ID, requestId)
      putExtra(EXTRA_ROUTED_FROM_EXTERNAL_PICKER, true)
    }
  }

  fun dispatchToSonvaPlayer(
    context: Context,
    sourceIntent: Intent,
  ): Boolean {
    ExternalAudioResolver.preserveReadPermissionIfPersistable(context, sourceIntent)
    val playerIntent = buildSonvaPlayerIntent(context, sourceIntent) ?: return false
    return runCatching {
      context.startActivity(playerIntent)
      true
    }.getOrDefault(false)
  }
}
