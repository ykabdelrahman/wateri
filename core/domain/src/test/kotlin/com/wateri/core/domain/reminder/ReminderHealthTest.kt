package com.wateri.core.domain.reminder

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ReminderHealthTest {
    @Test
    fun `defaults are healthy`() {
        assertThat(ReminderHealth().isHealthy).isTrue()
        assertThat(ReminderHealth().remindersMayBeLate).isFalse()
    }

    @Test
    fun `inexact alarms or battery optimisation make reminders possibly late`() {
        assertThat(ReminderHealth(exactAlarmsAllowed = false).remindersMayBeLate).isTrue()
        assertThat(ReminderHealth(batteryOptimisationIgnored = false).remindersMayBeLate).isTrue()
        assertThat(ReminderHealth(batteryOptimisationIgnored = false).isHealthy).isFalse()
    }

    @Test
    fun `notifications off is unhealthy but not late`() {
        val health = ReminderHealth(notificationsEnabled = false)
        assertThat(health.remindersMayBeLate).isFalse()
        assertThat(health.isHealthy).isFalse()
    }
}
