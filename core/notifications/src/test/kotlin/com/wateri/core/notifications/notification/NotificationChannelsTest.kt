package com.wateri.core.notifications.notification

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.media.AudioAttributes
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.notifications.testSticker
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationChannelsTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val manager = app.getSystemService(NotificationManager::class.java)
    private val channels = NotificationChannels(app)

    private fun ids() = manager.notificationChannels.map { it.id }.toSet()

    private fun legacy(id: String) =
        manager.createNotificationChannel(NotificationChannel(id, id, NotificationManager.IMPORTANCE_HIGH))

    @Test
    fun `a bundled tone gets its own versioned channel playing the raw file by name`() {
        val id = channels.ensureReminder(ReminderSound.DROPLET, vibrate = true)

        assertThat(id).isEqualTo("reminder_v2_droplet_vib")
        val channel = manager.getNotificationChannel(id)
        assertThat(channel.importance).isEqualTo(NotificationManager.IMPORTANCE_HIGH)
        assertThat(channel.sound.toString()).isEqualTo("android.resource://${app.packageName}/raw/notif_droplet")
        assertThat(channel.audioAttributes.usage).isEqualTo(AudioAttributes.USAGE_NOTIFICATION)
        assertThat(channel.shouldVibrate()).isTrue()
    }

    @Test
    fun `the vibrate choice is part of the id and of the channel`() {
        val id = channels.ensureReminder(ReminderSound.CHIME, vibrate = false)

        assertThat(id).isEqualTo("reminder_v2_chime_novib")
        assertThat(manager.getNotificationChannel(id).shouldVibrate()).isFalse()
        assertThat(NotificationChannels.reminderChannelId(ReminderSound.CHIME, vibrate = true))
            .isEqualTo("reminder_v2_chime_vib")
    }

    @Test
    fun `silent has no sound but still vibrates and heads up`() {
        val channel = manager.getNotificationChannel(channels.ensureReminder(ReminderSound.SILENT, vibrate = true))

        assertThat(channel.sound).isNull()
        assertThat(channel.shouldVibrate()).isTrue()
        assertThat(channel.importance).isEqualTo(NotificationManager.IMPORTANCE_HIGH)
    }

    @Test
    fun `phone default plays the system notification tone`() {
        val channel =
            manager.getNotificationChannel(channels.ensureReminder(ReminderSound.SYSTEM_DEFAULT, vibrate = true))

        assertThat(channel.sound).isEqualTo(Settings.System.DEFAULT_NOTIFICATION_URI)
    }

    @Test
    fun `legacy reminder channels and stale versioned ones are deleted, others are kept`() {
        listOf("reminders", "reminders_sound_pour", "reminder_v2_ping_vib", "test").forEach(::legacy)
        channels.ensureStatic()

        channels.ensureReminder(ReminderSound.DROPLET, vibrate = true)

        assertThat(ids()).containsExactly("reminder_v2_droplet_vib", "achievements", "summary", "test")
    }

    @Test
    fun `switching sound replaces the reminder channel`() {
        channels.ensureReminder(ReminderSound.DROPLET, vibrate = true)
        channels.ensureReminder(ReminderSound.CHIME, vibrate = true)

        assertThat(ids()).containsExactly("reminder_v2_chime_vib")
    }

    @Test
    fun `static channels never delete the reminder channel`() {
        channels.ensureReminder(ReminderSound.BUBBLES, vibrate = true)

        channels.ensureStatic()

        assertThat(ids()).containsExactly("reminder_v2_bubbles_vib", "achievements", "summary")
    }

    @Test
    fun `posting the daily summary leaves the reminder channel in place`() {
        val id = channels.ensureReminder(ReminderSound.MARIMBA, vibrate = false)

        AndroidNotificationPoster(app, channels, testSticker).showSummary(SummaryContent(80, "1.6 L", "2 L"))

        assertThat(ids()).containsExactly(id, "achievements", "summary")
    }
}
