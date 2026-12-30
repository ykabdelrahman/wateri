package com.wateri.core.notifications.receiver

import android.Manifest
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.common.R as CommonR
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.domain.reminder.PlannedReminder
import com.wateri.core.domain.reminder.ReminderMessageFormatter
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.reminder.ReminderMessage
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.notifications.FakeClock
import com.wateri.core.notifications.alarm.ReminderIntents
import com.wateri.core.notifications.at
import com.wateri.core.notifications.cup
import com.wateri.core.notifications.notification.AndroidNotificationPoster
import com.wateri.core.notifications.notification.AndroidReminderStrings
import com.wateri.core.notifications.notification.NotificationChannels
import com.wateri.core.notifications.notification.NotificationIds
import com.wateri.core.notifications.notification.ReminderFireHandler
import com.wateri.core.notifications.profile
import com.wateri.core.notifications.testSticker
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The real alarm path on Robolectric: broadcast → Hilt-style injection → [ReminderFireHandler] gate →
 * [AndroidNotificationPoster] → `NotificationManager`, then the notification's own cup button.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = ReceiverTestApp::class)
class ReminderAlarmReceiverTest {
    private val app = ApplicationProvider.getApplicationContext<ReceiverTestApp>()
    private val manager = app.getSystemService(NotificationManager::class.java)
    private val clock = FakeClock(at("2026-10-21T10:05"))
    private val scheduler = CountingScheduler()
    private val quickLog = RecordingQuickLog()
    private val today = LocalDate.of(2026, 10, 21)
    private val reminder = PlannedReminder(id = 5, at = at("2026-10-21T10:00"), checkpointPercent = null, day = today)

    @Before
    fun setUp() {
        Locale.setDefault(Locale.US)
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val poster = AndroidNotificationPoster(app, NotificationChannels(app), testSticker)
        val settings = mockk<SettingsRepository> { coEvery { get() } returns AppSettings(soundsEnabled = false) }
        val profiles = mockk<ProfileRepository> { coEvery { get() } returns profile(goal = 2_000.0) }
        val handler = ReminderFireHandler(
            reminders = mockk<ReminderRepository> {
                coEvery { getSettings() } returns ReminderSettings(
                    messages = listOf(ReminderMessage(1, "#name, #currentpercentage of #dailygoal")),
                )
                coEvery { getStaticReminders() } returns emptyList()
            },
            profiles = profiles,
            logs = mockk<DrinkLogRepository> {
                coEvery { totalHydratedForDay(today) } returns Milliliters(500.0)
                coEvery { lastLoggedAt() } returns null
            },
            cups = mockk<CupRepository> {
                every { observeActive() } returns flowOf(listOf(cup(1, 250.0), cup(2, 350.0, "Tea")))
            },
            settings = settings,
            poster = poster,
            strings = AndroidReminderStrings(app),
            clock = clock,
            formatter = ReminderMessageFormatter(),
            diagnostics = DiagnosticsLog.NONE,
        )
        app.inject = { receiver ->
            when (receiver) {
                is ReminderAlarmReceiver -> {
                    receiver.handler = handler
                    receiver.scheduler = scheduler
                    receiver.profiles = profiles
                    receiver.clock = clock
                    receiver.diagnostics = DiagnosticsLog.NONE
                }

                is QuickLogReceiver -> {
                    receiver.quickLog = quickLog
                    receiver.settings = settings
                    receiver.poster = poster
                    receiver.diagnostics = DiagnosticsLog.NONE
                }

                else -> error("unexpected $receiver")
            }
        }
    }

    @Test
    fun `an alarm in time posts the reminder with cup buttons and re-arms`() {
        app.sendBroadcast(ReminderIntents.reminderIntent(app, reminder))
        awaitUntil { scheduler.rescheduled.get() == 1 }

        val notification = shadowOf(manager).getNotification(NotificationIds.REMINDER)
        assertThat(notification).isNotNull()
        assertThat(notification.smallIcon?.resId).isEqualTo(CommonR.drawable.wateri_mark)
        assertThat(notification.getLargeIcon()).isNotNull()
        assertThat(shadowOf(notification).contentTitle).isEqualTo("Time to hydrate")
        assertThat(shadowOf(notification).contentText).isEqualTo("Sam, 25% of 2000 ml")
        assertThat(notification.actions.map { it.title.toString() }).containsExactly("250 ml", "350 ml").inOrder()
    }

    @Test
    fun `the gate blocks a late alarm, posts nothing and still re-arms`() {
        clock.now = at("2026-10-21T11:30")
        app.sendBroadcast(ReminderIntents.reminderIntent(app, reminder))
        awaitUntil { scheduler.rescheduled.get() == 1 }

        assertThat(shadowOf(manager).size()).isEqualTo(0)
    }

    @Test
    fun `an alarm armed inexactly gets the larger lateness allowance`() {
        clock.now = at("2026-10-21T11:30")
        app.sendBroadcast(ReminderIntents.reminderIntent(app, reminder, armedInexact = true))
        awaitUntil { scheduler.rescheduled.get() == 1 }

        assertThat(shadowOf(manager).getNotification(NotificationIds.REMINDER)).isNotNull()
    }

    @Test
    fun `a cup button logs that cup, dismisses the reminder and tells the widgets`() {
        app.sendBroadcast(ReminderIntents.reminderIntent(app, reminder))
        awaitUntil { scheduler.rescheduled.get() == 1 }
        val second = shadowOf(manager).getNotification(NotificationIds.REMINDER).actions[1]

        second.actionIntent.send()
        awaitUntil { shadowOf(app).broadcastIntents.any { it.action == ReminderIntents.ACTION_DRINK_LOGGED } }

        assertThat(quickLog.rows).containsExactly(2L to DrinkLogSource.NOTIFICATION)
        assertThat(shadowOf(manager).getNotification(NotificationIds.REMINDER)).isNull()
    }

    @Test
    fun `an alarm with another action is ignored`() {
        app.sendBroadcast(ReminderIntents.reminderIntent(app, reminder).setAction("com.wateri.action.OTHER"))
        settle()

        assertThat(scheduler.rescheduled.get()).isEqualTo(0)
        assertThat(shadowOf(manager).size()).isEqualTo(0)
    }
}
