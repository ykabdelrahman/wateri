package com.wateri.core.model.reminder

import com.google.common.truth.Truth.assertThat
import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY
import org.junit.Test

class WeekDayPresetTest {
    private val western = setOf(SATURDAY, SUNDAY)
    private val arab = setOf(FRIDAY, SATURDAY)

    @Test
    fun `presets follow the weekend they are given`() {
        assertThat(WeekDayPreset.WEEKENDS.days(arab)).containsExactly(FRIDAY, SATURDAY)
        assertThat(WeekDayPreset.WEEKDAYS.days(arab)).containsExactly(SUNDAY, MONDAY, TUESDAY, WEDNESDAY, THURSDAY)
        assertThat(WeekDayPreset.WEEKDAYS.days(western)).containsExactly(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY)
        assertThat(WeekDayPreset.EVERY_DAY.days(arab)).hasSize(7)
    }

    @Test
    fun `a stored set is named only when it equals the locale's preset`() {
        assertThat(WeekDayPreset.of(arab, arab)).isEqualTo(WeekDayPreset.WEEKENDS)
        assertThat(WeekDayPreset.of(DayOfWeek.entries.toSet(), arab)).isEqualTo(WeekDayPreset.EVERY_DAY)
        // A Sat/Sun "Weekends" saved before the switch to an Arabic region is kept, but no longer called Weekends.
        assertThat(WeekDayPreset.of(western, arab)).isNull()
        assertThat(WeekDayPreset.of(western, western)).isEqualTo(WeekDayPreset.WEEKENDS)
        assertThat(WeekDayPreset.of(emptySet(), western)).isNull()
    }
}
