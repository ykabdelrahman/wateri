package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.feature.settings.reminders.ReminderLabels
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY
import java.util.Locale
import org.junit.Test

class ReminderWeekDaysLabelsTest {
    @Test
    fun `days run in week order from the first day`() {
        assertThat(ReminderLabels.orderedDays(SATURDAY))
            .containsExactly(SATURDAY, SUNDAY, MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY).inOrder()
        assertThat(ReminderLabels.orderedDays(SUNDAY).first()).isEqualTo(SUNDAY)
    }

    @Test
    fun `short names follow the week order in both languages`() {
        val days = setOf(MONDAY, FRIDAY, SATURDAY)
        assertThat(ReminderLabels.shortDays(days, SUNDAY, Locale.ENGLISH, ", ")).isEqualTo("Mon, Fri, Sat")
        assertThat(ReminderLabels.shortDays(days, SATURDAY, Locale.forLanguageTag("ar-JO-u-nu-latn"), "، "))
            .isEqualTo("السبت، الاثنين، الجمعة")
    }
}
