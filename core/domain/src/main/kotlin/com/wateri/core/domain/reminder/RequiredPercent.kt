package com.wateri.core.domain.reminder

import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderType
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.roundToInt

/** The `#requiredpercent` value: where the user "should be" now. */
object RequiredPercent {
    /**
     * A WATER_LEVEL checkpoint's own percent; otherwise the share of the day's reminder span that has elapsed at
     * [now], clamped to 0..100. The span is the settings window (start..end), except for STATIC (fixed-time)
     * reminders, whose start/end are never shown: there it runs from the first to the last enabled slot of
     * [staticReminders] (placed on the app day like the planner does, so slots after midnight sort last). With
     * fewer than two enabled slots that span is empty, so the settings window is used instead.
     */
    fun at(
        now: Instant,
        planned: PlannedReminder,
        settings: ReminderSettings,
        zone: ZoneId,
        dayStartAt: LocalTime = LocalTime.MIDNIGHT,
        staticReminders: List<Reminder> = emptyList(),
    ): Int {
        planned.checkpointPercent?.let { return it }
        val (start, end) = staticSpan(settings, staticReminders, planned, dayStartAt)
            ?: ReminderPlanner.window(settings, planned.day, dayStartAt)
        val startAt = start.atZone(zone).toInstant()
        val total = Duration.between(startAt, end.atZone(zone).toInstant()).seconds
        if (total <= 0) return FULL
        val elapsed = Duration.between(startAt, now).seconds
        return (elapsed * 100.0 / total).roundToInt().coerceIn(0, FULL)
    }

    private fun staticSpan(
        settings: ReminderSettings,
        staticReminders: List<Reminder>,
        planned: PlannedReminder,
        dayStartAt: LocalTime,
    ): Pair<LocalDateTime, LocalDateTime>? {
        if (settings.type != ReminderType.STATIC) return null
        val slots = staticReminders.filter { it.isEnabled }
            .map { ReminderPlanner.localDateTime(planned.day, it.timeOfDay, dayStartAt) }
            .distinct()
            .sorted()
        if (slots.size < 2) return null
        return slots.first() to slots.last()
    }

    private const val FULL = 100
}
