package com.wateri.core.domain.reminder

import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderType
import com.wateri.core.model.reminder.WaterLevelCheckpoint
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Turns [ReminderSettings] into concrete alarm times (analysis §1, "Reminder types").
 *
 * A local time belongs to app day `D`: times at/after `dayStartAt` fall on calendar date `D`, earlier times on
 * `D + 1` (with the default 00:00 start that is simply date `D`). INTERVAL / WATER_LEVEL windows whose end is
 * not after their start wrap past midnight.
 */
object ReminderPlanner {
    /** Request-code bases so slots of different types never share an id. Static ids are the reminder ids. */
    const val INTERVAL_ID_BASE = 100_000
    const val WATER_LEVEL_ID_BASE = 200_000

    private val FULL_DAY: Duration = Duration.ofDays(1)

    fun planDay(
        settings: ReminderSettings,
        staticReminders: List<Reminder>,
        day: LocalDate,
        zone: ZoneId,
        dayStartAt: LocalTime = LocalTime.MIDNIGHT,
    ): List<PlannedReminder> {
        if (!settings.isEnabled || day.dayOfWeek !in settings.weekDays) return emptyList()
        val plan = when (settings.type) {
            ReminderType.STATIC -> planStatic(staticReminders, day, zone, dayStartAt)
            ReminderType.INTERVAL -> planInterval(settings, day, zone, dayStartAt)
            ReminderType.WATER_LEVEL -> planWaterLevel(settings, day, zone, dayStartAt)
        }
        // A DST gap can map two local slots onto one instant; notify once.
        return plan.sortedBy { it.at }.distinctBy { it.at }
    }

    /**
     * What to arm right now: for every slot id, its first occurrence strictly after [now] (the original rolls a
     * passed slot to tomorrow). Yesterday's plan is included because a window wrapping past midnight still has
     * slots ahead. Sorted by time.
     */
    fun planUpcoming(
        settings: ReminderSettings,
        staticReminders: List<Reminder>,
        now: Instant,
        zone: ZoneId,
        dayStartAt: LocalTime = LocalTime.MIDNIGHT,
    ): List<PlannedReminder> {
        val today = DayWindow.dayOf(now, dayStartAt, zone)
        return (-1L..1L).flatMap { planDay(settings, staticReminders, today.plusDays(it), zone, dayStartAt) }
            .filter { it.at.isAfter(now) }
            .groupBy { it.id }
            .map { (_, slots) -> slots.minBy { it.at } }
            .sortedBy { it.at }
    }

    /** The local date-time on which [time] falls within app day [day]. */
    fun localDateTime(day: LocalDate, time: LocalTime, dayStartAt: LocalTime): LocalDateTime =
        if (time < dayStartAt) day.plusDays(1).atTime(time) else day.atTime(time)

    /** Start and (exclusive of a full wrap) end of the settings window on [day]. */
    fun window(settings: ReminderSettings, day: LocalDate, dayStartAt: LocalTime): Pair<LocalDateTime, LocalDateTime> {
        val start = localDateTime(day, settings.start, dayStartAt)
        var end = start.toLocalDate().atTime(settings.end)
        if (!end.isAfter(start)) end = end.plusDays(1)
        return start to end
    }

    private fun planStatic(reminders: List<Reminder>, day: LocalDate, zone: ZoneId, dayStartAt: LocalTime) =
        reminders.filter { it.isEnabled }.map {
            PlannedReminder(
                id = it.id.toInt(),
                at = localDateTime(day, it.timeOfDay, dayStartAt).atZone(zone).toInstant(),
                day = day,
            )
        }

    private fun planInterval(
        settings: ReminderSettings,
        day: LocalDate,
        zone: ZoneId,
        dayStartAt: LocalTime,
    ): List<PlannedReminder> {
        val (start, end) = window(settings, day, dayStartAt)
        val limit = start.plus(FULL_DAY)
        return generateSequence(start) { it.plusMinutes(settings.intervalMinutes.toLong()) }
            .takeWhile { !it.isAfter(end) && it.isBefore(limit) }
            .mapIndexed { index, time ->
                PlannedReminder(id = INTERVAL_ID_BASE + index, at = time.atZone(zone).toInstant(), day = day)
            }
            .toList()
    }

    /**
     * The original's `n6b.b`: step = window minutes / 7 (integer, at least 1); checkpoint i sits at
     * `min(i * step, window)` after start. So 08:00–22:00 gives exact 2 h steps but 08:00–19:00 ends at 18:58.
     */
    private fun planWaterLevel(
        settings: ReminderSettings,
        day: LocalDate,
        zone: ZoneId,
        dayStartAt: LocalTime,
    ): List<PlannedReminder> {
        val (start, end) = window(settings, day, dayStartAt)
        val percents = WaterLevelCheckpoint.DEFAULT_PERCENTS
        val windowMinutes = Duration.between(start, end).toMinutes()
        val step = (windowMinutes / (percents.size - 1)).coerceAtLeast(1)
        return percents.mapIndexed { index, percent ->
            PlannedReminder(
                id = WATER_LEVEL_ID_BASE + index,
                at = start.plusMinutes(minOf(index * step, windowMinutes)).atZone(zone).toInstant(),
                checkpointPercent = percent,
                day = day,
            )
        }
    }
}
