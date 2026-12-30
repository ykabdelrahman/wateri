package com.wateri.core.notifications.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import com.wateri.core.common.locale.AppLocales
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.notifications.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The notification channels. Android fixes a channel's sound and vibration once it exists, so every
 * (sound, vibrate) pair gets its own reminder channel id ([reminderChannelId]) and [ensureReminder] deletes the
 * others. The achievements and summary channels come from [ensureStatic], which never deletes anything, so posting
 * the daily summary cannot remove (and so dismiss) the reminder channel.
 */
@Singleton
class NotificationChannels @Inject constructor(@ApplicationContext private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    /** Channel names follow the app language; re-created on each call, so a language switch shows up. */
    private val res get() = AppLocales.localized(context).resources

    /** Creates/updates the achievements and summary channels. */
    fun ensureStatic() {
        manager.createNotificationChannels(listOf(achievements(), summary()))
    }

    /**
     * Creates/updates the reminder channel for [sound] and [vibrate] and returns its id. Deletes the legacy
     * `reminders` / `reminders_*` channels and every other `reminder_v2_*` channel.
     */
    fun ensureReminder(sound: ReminderSound, vibrate: Boolean): String {
        val id = reminderChannelId(sound, vibrate)
        manager.notificationChannels
            .map { it.id }
            .filter { it != id && isReminderChannel(it) }
            .forEach { manager.deleteNotificationChannel(it) }
        manager.createNotificationChannel(reminders(id, sound, vibrate))
        return id
    }

    private fun reminders(id: String, sound: ReminderSound, vibrate: Boolean) = NotificationChannel(
        id,
        res.getString(R.string.notifications_channel_reminders),
        NotificationManager.IMPORTANCE_HIGH,
    ).apply {
        description = res.getString(R.string.notifications_channel_reminders_description)
        enableVibration(vibrate)
        val uri = sound.uri(context)
        if (uri == null) setSound(null, null) else setSound(uri, notificationAudio())
    }

    private fun achievements() = NotificationChannel(
        ACHIEVEMENTS,
        res.getString(R.string.notifications_channel_achievements),
        NotificationManager.IMPORTANCE_DEFAULT,
    ).apply { description = res.getString(R.string.notifications_channel_achievements_description) }

    private fun summary() = NotificationChannel(
        SUMMARY,
        res.getString(R.string.notifications_channel_summary),
        NotificationManager.IMPORTANCE_DEFAULT,
    ).apply { description = res.getString(R.string.notifications_channel_summary_description) }

    companion object {
        const val ACHIEVEMENTS = "achievements"
        const val SUMMARY = "summary"

        /** Prefix of the current reminder channels. Bump the version (never reuse an id) to reset them all. */
        const val REMINDER_PREFIX = "reminder_v2_"

        /** Ids of the first scheme: `reminders` (default sound) and `reminders_<raw name>`. */
        private const val LEGACY_REMINDERS = "reminders"

        /** `reminder_v2_<sound key>_<vib|novib>`. */
        fun reminderChannelId(sound: ReminderSound, vibrate: Boolean): String =
            REMINDER_PREFIX + sound.key + if (vibrate) "_vib" else "_novib"

        internal fun isReminderChannel(id: String): Boolean =
            id == LEGACY_REMINDERS || id.startsWith("${LEGACY_REMINDERS}_") || id.startsWith(REMINDER_PREFIX)

        /**
         * Channel sounds use the notification usage, as the platform does for its own default. A function, not a
         * constant, so plain JVM tests can load this class.
         */
        internal fun notificationAudio(): AudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }
}
