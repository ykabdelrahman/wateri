package com.wateri.core.model.reminder

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class ReminderSettingsTest {
    @Test
    fun `defaults match the original app`() {
        val settings = ReminderSettings()
        assertThat(settings.type).isEqualTo(ReminderType.STATIC)
        assertThat(settings.intervalMinutes).isEqualTo(60)
        assertThat(settings.weekDays).hasSize(7)
        assertThat(ReminderDefaults.STATIC_TIMES).hasSize(8)
        assertThat(settings.alarmClockMode).isEqualTo(AlarmClockMode.AUTO)
    }

    @Test
    fun `rejects unsupported interval`() {
        assertThrows(IllegalArgumentException::class.java) { ReminderSettings(intervalMinutes = 20) }
    }
}
