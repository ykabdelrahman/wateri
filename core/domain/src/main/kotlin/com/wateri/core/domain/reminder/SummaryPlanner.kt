package com.wateri.core.domain.reminder

import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.reminder.ReminderSettings
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** An end-of-day summary alarm for app day [day]. */
data class PlannedSummary(val at: Instant, val day: LocalDate)

/**
 * The end-of-day summary ("You reached X % today") fires at `ReminderSettings.summaryAt` (the user's summary time,
 * else the reminder window's `end`) when `summaryEnabled`: its first occurrence after the window start, so a time
 * after midnight still reports the day before. It is independent of the master reminder toggle and of the week-day
 * filter, like the original's report.
 */
object SummaryPlanner {
    /** Request code of the summary alarm (next to the original's day-reset code 920115). */
    const val REQUEST_CODE = 920_116

    fun planDay(
        settings: ReminderSettings,
        day: LocalDate,
        zone: ZoneId,
        dayStartAt: LocalTime = LocalTime.MIDNIGHT,
    ): PlannedSummary? {
        if (!settings.summaryEnabled) return null
        val (_, at) = ReminderPlanner.window(settings.copy(end = settings.summaryAt), day, dayStartAt)
        return PlannedSummary(at = at.atZone(zone).toInstant(), day = day)
    }

    /** The first summary after [now] among yesterday's (a window may end after midnight), today's and tomorrow's. */
    fun next(
        settings: ReminderSettings,
        now: Instant,
        zone: ZoneId,
        dayStartAt: LocalTime = LocalTime.MIDNIGHT,
    ): PlannedSummary? {
        val today = DayWindow.dayOf(now, dayStartAt, zone)
        return (-1L..1L).map { today.plusDays(it) }
            .mapNotNull { planDay(settings, it, zone, dayStartAt) }
            .firstOrNull { it.at.isAfter(now) }
    }
}
