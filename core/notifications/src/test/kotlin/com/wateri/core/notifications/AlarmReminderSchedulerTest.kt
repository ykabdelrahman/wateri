package com.wateri.core.notifications

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.notifications.alarm.AlarmReminderScheduler
import com.wateri.core.notifications.alarm.ReminderAlarmMode
import com.wateri.core.notifications.notification.NotificationChannels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AlarmReminderSchedulerTest {
    private var settings = ReminderSettings()
    private var statics = listOf(
        Reminder(1, LocalTime.of(8, 0), isEnabled = true, isDefault = true),
        Reminder(2, LocalTime.of(12, 0), isEnabled = true, isDefault = true),
    )
    private val reminderRepo = mockk<ReminderRepository> {
        coEvery { getSettings() } answers { settings }
        coEvery { getStaticReminders() } answers { statics }
    }
    private val profileRepo = mockk<ProfileRepository> { coEvery { get() } returns profile() }
    private val channels = mockk<NotificationChannels>(relaxUnitFun = true) {
        every { ensureReminder(any(), any()) } returns "reminder_v2_droplet_vib"
    }
    private val alarms = FakeAlarms()
    private val ids = MemoryIds()
    private val clock = FakeClock(at("2026-10-21T09:00"))
    private val diagnostics = RecordingDiagnostics()
    private val scheduler = AlarmReminderScheduler(reminderRepo, profileRepo, alarms, ids, channels, clock, diagnostics)

    @Test
    fun `arms each slot's next occurrence exactly plus day reset and summary`() = runTest {
        scheduler.rescheduleAll()
        assertThat(alarms.reminders.mapValues { it.value.first.at.local() })
            .containsExactly(1, "2026-10-22T08:00", 2, "2026-10-21T12:00")
        assertThat(alarms.reminders.values.all { it.second }).isTrue()
        assertThat(alarms.dayReset).isEqualTo(at("2026-10-22T00:00") to true)
        assertThat(alarms.summary?.at?.local()).isEqualTo("2026-10-21T19:00")
        assertThat(ids.ids).containsExactly(1, 2)
        verify { channels.ensureStatic() }
        verify { channels.ensureReminder(ReminderSound.DROPLET, true) }
    }

    @Test
    fun `falls back to inexact alarms without the exact permission`() = runTest {
        alarms.exactAllowed = false
        scheduler.rescheduleAll()
        assertThat(alarms.reminders.values.none { it.second }).isTrue()
        assertThat(alarms.dayReset?.second).isFalse()
    }

    @Test
    fun `cancels slots that disappeared from the plan`() = runTest {
        scheduler.rescheduleAll()
        statics = statics.take(1)
        scheduler.rescheduleAll()
        assertThat(alarms.cancelled).containsAtLeast(1, 2)
        assertThat(alarms.reminders.keys).containsExactly(1)
        assertThat(ids.ids).containsExactly(1)
    }

    @Test
    fun `master toggle off clears reminders but keeps day reset and summary`() = runTest {
        scheduler.rescheduleAll()
        settings = settings.copy(isEnabled = false)
        scheduler.rescheduleAll()
        assertThat(alarms.reminders).isEmpty()
        assertThat(alarms.dayReset).isNotNull()
        assertThat(alarms.summary).isNotNull()
    }

    @Test
    fun `summary disabled cancels the summary alarm`() = runTest {
        scheduler.rescheduleAll()
        settings = settings.copy(summaryEnabled = false)
        scheduler.rescheduleAll()
        assertThat(alarms.summary).isNull()
    }

    @Test
    fun `cancelAll removes everything`() = runTest {
        scheduler.rescheduleAll()
        scheduler.cancelAll()
        assertThat(alarms.reminders).isEmpty()
        assertThat(alarms.dayReset).isNull()
        assertThat(alarms.summary).isNull()
        assertThat(ids.ids).isEmpty()
    }

    @Test
    fun `channel follows the configured sound`() = runTest {
        settings = settings.copy(sound = ReminderSound.MARIMBA, vibrate = false)
        scheduler.rescheduleAll()
        verify { channels.ensureReminder(ReminderSound.MARIMBA, false) }
    }

    @Test
    fun `remembers whether alarms were armed exactly`() = runTest {
        scheduler.rescheduleAll()
        assertThat(ids.exactAllowed).isTrue()
        alarms.exactAllowed = false
        scheduler.rescheduleAll()
        assertThat(ids.exactAllowed).isFalse()
    }

    @Test
    fun `re-arms exactly when the grant comes back without a broadcast`() = runTest {
        alarms.exactAllowed = false
        scheduler.rescheduleAll()
        assertThat(alarms.reminders.values.none { it.second }).isTrue()
        alarms.exactAllowed = true
        assertThat(scheduler.rescheduleIfPermissionChanged()).isTrue()
        assertThat(alarms.reminders.values.all { it.second }).isTrue()
        assertThat(alarms.dayReset?.second).isTrue()
    }

    @Test
    fun `does nothing when the grant is unchanged`() = runTest {
        scheduler.rescheduleAll()
        alarms.reminders.clear()
        assertThat(scheduler.rescheduleIfPermissionChanged()).isFalse()
        assertThat(alarms.reminders).isEmpty()
    }

    @Test
    fun `reschedules on the first check when nothing was recorded yet`() = runTest {
        assertThat(scheduler.rescheduleIfPermissionChanged()).isTrue()
        assertThat(alarms.reminders).isNotEmpty()
    }

    @Test
    fun `a revoked grant is noticed too`() = runTest {
        scheduler.rescheduleAll()
        alarms.exactAllowed = false
        assertThat(scheduler.rescheduleIfPermissionChanged()).isTrue()
        assertThat(alarms.reminders.values.none { it.second }).isTrue()
    }

    @Test
    fun `stock ROMs arm reminders as exact alarms`() = runTest {
        scheduler.rescheduleAll()
        assertThat(alarms.modes.values.toSet()).containsExactly(ReminderAlarmMode.EXACT)
    }

    @Test
    fun `alarm clock ROMs arm reminders as alarm clocks by default`() = runTest {
        alarms.alarmClockOem = true
        scheduler.rescheduleAll()
        assertThat(alarms.modes.values.toSet()).containsExactly(ReminderAlarmMode.ALARM_CLOCK)
        // Day reset and summary are not alarm clocks: they stay plain exact alarms.
        assertThat(alarms.dayReset?.second).isTrue()
    }

    @Test
    fun `the user's alarm clock mode overrides the ROM default`() = runTest {
        settings = ReminderSettings(alarmClockMode = AlarmClockMode.ALWAYS)
        scheduler.rescheduleAll()
        assertThat(alarms.modes.values.toSet()).containsExactly(ReminderAlarmMode.ALARM_CLOCK)
        alarms.alarmClockOem = true
        settings = ReminderSettings(alarmClockMode = AlarmClockMode.NEVER)
        scheduler.rescheduleAll()
        assertThat(alarms.modes.values.toSet()).containsExactly(ReminderAlarmMode.EXACT)
    }

    @Test
    fun `without the exact grant even alarm clock ROMs get inexact reminders`() = runTest {
        alarms.alarmClockOem = true
        alarms.exactAllowed = false
        scheduler.rescheduleAll()
        assertThat(alarms.modes.values.toSet()).containsExactly(ReminderAlarmMode.INEXACT)
    }

    @Test
    fun `logs how the alarms were armed and when they fire`() = runTest {
        scheduler.rescheduleAll()
        assertThat(diagnostics.text).contains("scheduled 2 reminders mode=EXACT (exactAllowed=true")
        assertThat(diagnostics.text).contains("next=[2@2026-10-21T12:00+03:00, 1@2026-10-22T08:00+03:00]")
    }
}
