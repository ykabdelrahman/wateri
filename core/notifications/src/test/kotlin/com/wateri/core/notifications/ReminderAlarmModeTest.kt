package com.wateri.core.notifications

import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.model.reminder.AlarmClockMode.ALWAYS
import com.wateri.core.model.reminder.AlarmClockMode.AUTO
import com.wateri.core.model.reminder.AlarmClockMode.NEVER
import com.wateri.core.notifications.alarm.AlarmClockOems
import com.wateri.core.notifications.alarm.ReminderAlarmMode
import com.wateri.core.notifications.alarm.ReminderAlarmMode.ALARM_CLOCK
import com.wateri.core.notifications.alarm.ReminderAlarmMode.EXACT
import com.wateri.core.notifications.alarm.ReminderAlarmMode.INEXACT
import org.junit.Test

class ReminderAlarmModeTest {
    private fun select(exact: Boolean, oem: Boolean, mode: AlarmClockMode) = ReminderAlarmMode.select(
        exactAllowed = exact,
        alarmClockOem = oem,
        alarmClockMode = mode,
    )

    @Test
    fun `every combination`() {
        assertThat(select(exact = true, oem = false, mode = AUTO)).isEqualTo(EXACT)
        assertThat(select(exact = true, oem = true, mode = AUTO)).isEqualTo(ALARM_CLOCK)
        assertThat(select(exact = true, oem = false, mode = ALWAYS)).isEqualTo(ALARM_CLOCK)
        assertThat(select(exact = true, oem = true, mode = ALWAYS)).isEqualTo(ALARM_CLOCK)
        assertThat(select(exact = true, oem = false, mode = NEVER)).isEqualTo(EXACT)
        assertThat(select(exact = true, oem = true, mode = NEVER)).isEqualTo(EXACT)
        AlarmClockMode.entries.forEach { mode ->
            assertThat(select(exact = false, oem = true, mode = mode)).isEqualTo(INEXACT)
            assertThat(select(exact = false, oem = false, mode = mode)).isEqualTo(INEXACT)
        }
    }

    @Test
    fun `alarm clock brands exclude transsion samsung and stock ROMs`() {
        assertThat(AlarmClockOems.matches("Xiaomi", "Redmi")).isTrue()
        assertThat(AlarmClockOems.matches(null, "POCO")).isTrue()
        assertThat(AlarmClockOems.matches("HUAWEI", "HONOR")).isTrue()
        assertThat(AlarmClockOems.matches("OnePlus", "OnePlus")).isTrue()
        assertThat(AlarmClockOems.matches("realme", "realme")).isTrue()
        assertThat(AlarmClockOems.matches("vivo", "iQOO")).isTrue()
        assertThat(AlarmClockOems.matches("INFINIX MOBILITY LIMITED", "Infinix")).isFalse()
        assertThat(AlarmClockOems.matches("TECNO", "TECNO")).isFalse()
        assertThat(AlarmClockOems.matches("itel", "itel")).isFalse()
        assertThat(AlarmClockOems.matches("samsung", "samsung")).isFalse()
        assertThat(AlarmClockOems.matches("Google", "google")).isFalse()
        assertThat(AlarmClockOems.matches(null, null)).isFalse()
    }
}
