package com.wateri.core.notifications.receiver

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.notifications.alarm.ReminderIntents
import com.wateri.core.notifications.notification.AndroidNotificationPoster
import com.wateri.core.notifications.notification.NotificationChannels
import com.wateri.core.notifications.testSticker
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = ReceiverTestApp::class)
class QuickLogReceiverTest {
    private val app = ApplicationProvider.getApplicationContext<ReceiverTestApp>()
    private val manager = app.getSystemService(NotificationManager::class.java)
    private val quickLog = RecordingQuickLog()
    private var soundsEnabled = false
    private var pours = 0

    @Before
    fun setUp() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        manager.createNotificationChannel(NotificationChannel("test", "Test", NotificationManager.IMPORTANCE_HIGH))
        val posted = Notification.Builder(app, "test").setSmallIcon(android.R.drawable.ic_dialog_info).build()
        manager.notify(NOTIFICATION_ID, posted)
        val poster = AndroidNotificationPoster(app, NotificationChannels(app), testSticker)
        val settings = mockk<SettingsRepository> {
            coEvery { get() } answers
                { AppSettings(soundsEnabled = soundsEnabled) }
        }
        app.inject = { receiver ->
            check(receiver is QuickLogReceiver) { "unexpected $receiver" }
            receiver.quickLog = quickLog
            receiver.settings = settings
            receiver.poster = poster
            receiver.diagnostics = DiagnosticsLog.NONE
            receiver.sound = QuickLogSound { pours++ }
        }
    }

    private fun quickLogIntent() = Intent(app, QuickLogReceiver::class.java).setAction(ReminderIntents.ACTION_QUICK_LOG)

    @Test
    fun `logs the cup as a notification drink, cancels the notification and broadcasts the change`() {
        app.sendBroadcast(
            quickLogIntent()
                .putExtra(ReminderIntents.EXTRA_CUP_ID, 3L)
                .putExtra(ReminderIntents.EXTRA_NOTIFICATION_ID, NOTIFICATION_ID),
        )
        awaitUntil { shadowOf(app).broadcastIntents.any { it.action == ReminderIntents.ACTION_DRINK_LOGGED } }

        assertThat(quickLog.rows).containsExactly(3L to DrinkLogSource.NOTIFICATION)
        assertThat(shadowOf(manager).getNotification(NOTIFICATION_ID)).isNull()
        val logged = shadowOf(app).broadcastIntents.single { it.action == ReminderIntents.ACTION_DRINK_LOGGED }
        assertThat(logged.`package`).isEqualTo(app.packageName)
        assertThat(pours).isEqualTo(0)
    }

    @Test
    fun `plays the pour feedback only when sounds are on`() {
        soundsEnabled = true
        app.sendBroadcast(quickLogIntent().putExtra(ReminderIntents.EXTRA_CUP_ID, 3L))
        awaitUntil { shadowOf(app).broadcastIntents.any { it.action == ReminderIntents.ACTION_DRINK_LOGGED } }

        assertThat(pours).isEqualTo(1)
    }

    @Test
    fun `without a cup id it only dismisses the notification`() {
        app.sendBroadcast(quickLogIntent().putExtra(ReminderIntents.EXTRA_NOTIFICATION_ID, NOTIFICATION_ID))
        settle()

        assertThat(shadowOf(manager).getNotification(NOTIFICATION_ID)).isNull()
        assertThat(quickLog.rows).isEmpty()
    }

    @Test
    fun `another action leaves everything alone`() {
        app.sendBroadcast(
            quickLogIntent().setAction(ReminderIntents.ACTION_SUMMARY)
                .putExtra(ReminderIntents.EXTRA_CUP_ID, 3L)
                .putExtra(ReminderIntents.EXTRA_NOTIFICATION_ID, NOTIFICATION_ID),
        )
        settle()

        assertThat(shadowOf(manager).getNotification(NOTIFICATION_ID)).isNotNull()
        assertThat(quickLog.rows).isEmpty()
    }

    private companion object {
        const val NOTIFICATION_ID = 7_001
    }
}
