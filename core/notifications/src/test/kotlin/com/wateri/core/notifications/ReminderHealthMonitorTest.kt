package com.wateri.core.notifications

import com.google.common.truth.Truth.assertThat
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.domain.reminder.ReminderHealth
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.notifications.alarm.AlarmReminderScheduler
import com.wateri.core.notifications.health.ReminderHealthMonitor
import com.wateri.core.notifications.health.ReminderHealthProbe
import com.wateri.core.notifications.notification.NotificationChannels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ReminderHealthMonitorTest {
    private var health = ReminderHealth(exactAlarmsAllowed = false, batteryOptimisationIgnored = false)
    private val alarms = FakeAlarms(exactAllowed = false)
    private val ids = MemoryIds()
    private val scheduler = AlarmReminderScheduler(
        reminders = mockk<ReminderRepository> {
            coEvery { getSettings() } returns ReminderSettings()
            coEvery { getStaticReminders() } returns emptyList()
        },
        profiles = mockk<ProfileRepository> { coEvery { get() } returns profile() },
        alarms = alarms,
        ids = ids,
        channels = mockk<NotificationChannels>(relaxed = true),
        clock = FakeClock(),
        diagnostics = RecordingDiagnostics(),
    )
    private val dispatcher = StandardTestDispatcher()
    private val monitor = ReminderHealthMonitor(
        probe = object : ReminderHealthProbe {
            override fun current() = health
        },
        scheduler = scheduler,
        diagnostics = RecordingDiagnostics(),
        dispatchers = object : DispatcherProvider {
            override val main = dispatcher
            override val io = dispatcher
            override val default = dispatcher
        },
    )

    @Test
    fun `starts healthy so no banner flashes before the first check`() {
        assertThat(monitor.health.value).isEqualTo(ReminderHealth())
    }

    @Test
    fun `check publishes the probed health`() = runTest {
        assertThat(monitor.check()).isEqualTo(health)
        assertThat(monitor.health.value.remindersMayBeLate).isTrue()
        health = ReminderHealth()
        monitor.check()
        assertThat(monitor.health.value.isHealthy).isTrue()
    }

    @Test
    fun `check re-arms exactly after the grant returns`() = runTest {
        scheduler.rescheduleAll()
        assertThat(ids.exactAllowed).isFalse()
        alarms.exactAllowed = true
        monitor.check()
        assertThat(ids.exactAllowed).isTrue()
        assertThat(alarms.dayReset?.second).isTrue()
    }

    @Test
    fun `refresh runs the check in the background`() = runTest(dispatcher) {
        monitor.refresh()
        dispatcher.scheduler.advanceUntilIdle()
        assertThat(monitor.health.value).isEqualTo(health)
    }
}
