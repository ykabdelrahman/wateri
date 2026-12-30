package com.wateri.core.notifications.notification

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import com.wateri.core.model.reminder.ReminderSound

/** What a preview did. [MUTED]: it was started, but the phone is on silent, vibrate or Do Not Disturb. */
enum class PreviewResult { PLAYING, MUTED, SILENT }

/** Plays reminder sounds on the sounds screen; one at a time, stopped when the screen goes away. */
interface SoundPreviewer {
    fun preview(sound: ReminderSound): PreviewResult

    /** True when notification sounds are muted right now (ringer silent/vibrate, volume 0 or Do Not Disturb). */
    fun isMuted(): Boolean

    fun stop()

    /** Plays nothing; for Compose previews and tests. */
    object None : SoundPreviewer {
        override fun preview(sound: ReminderSound) = PreviewResult.SILENT

        override fun isMuted() = false

        override fun stop() = Unit
    }
}

/** A single playback; [MediaPreviewPlayer] in the app, fakes in tests. */
interface PreviewPlayer {
    fun play(uri: Uri)

    fun release()
}

/**
 * [SoundPreviewer] that plays exactly the URI the reminder channel uses, on the notification usage, so the preview
 * sounds (and is muted) like the real reminder. Holds at most one player: a new preview releases the previous one.
 * Call from the main thread.
 */
class NotificationSoundPreviewer(
    context: Context,
    private val muted: () -> Boolean = systemMuteCheck(context.applicationContext),
    private val newPlayer: () -> PreviewPlayer = { MediaPreviewPlayer(context.applicationContext) },
) : SoundPreviewer {
    private val appContext = context.applicationContext
    private var current: PreviewPlayer? = null

    override fun preview(sound: ReminderSound): PreviewResult {
        stop()
        val uri = sound.uri(appContext) ?: return PreviewResult.SILENT
        current = newPlayer().also { it.play(uri) }
        return if (muted()) PreviewResult.MUTED else PreviewResult.PLAYING
    }

    override fun isMuted(): Boolean = muted()

    override fun stop() {
        current?.release()
        current = null
    }

    companion object {
        fun systemMuteCheck(context: Context): () -> Boolean = {
            val audio = context.getSystemService(AudioManager::class.java)
            val notifications = context.getSystemService(NotificationManager::class.java)
            audio.ringerMode != AudioManager.RINGER_MODE_NORMAL ||
                audio.getStreamVolume(AudioManager.STREAM_NOTIFICATION) == 0 ||
                notifications.currentInterruptionFilter > NotificationManager.INTERRUPTION_FILTER_ALL
        }
    }
}

/** One [MediaPlayer] on the notification usage; prepares asynchronously and releases itself when done. */
class MediaPreviewPlayer(private val context: Context) : PreviewPlayer {
    private var player: MediaPlayer? = null

    override fun play(uri: Uri) {
        val media = MediaPlayer()
        player = media
        runCatching {
            media.setAudioAttributes(NotificationChannels.notificationAudio())
            media.setDataSource(context, uri)
            media.setOnPreparedListener { it.start() }
            media.setOnCompletionListener { release() }
            media.setOnErrorListener { _, _, _ ->
                release()
                true
            }
            media.prepareAsync()
        }.onFailure { release() }
    }

    override fun release() {
        player?.let { runCatching { it.release() } }
        player = null
    }
}
