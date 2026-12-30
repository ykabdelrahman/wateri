package com.wateri.feature.settings.reminders

import java.time.LocalTime
import java.time.temporal.ChronoUnit

/** Time helpers for the reminder editor. */
internal object ReminderTimes {
    /** Where a new custom reminder's picker opens: the next full hour (23:40 → 00:00, 09:00 → 10:00). */
    fun nextFullHour(now: LocalTime): LocalTime = now.truncatedTo(ChronoUnit.HOURS).plusHours(1)
}
