package com.wateri.core.notifications.alarm

import com.wateri.core.domain.reminder.PlannedReminder
import com.wateri.core.domain.reminder.PlannedSummary
import com.wateri.core.domain.reminder.ReminderPlanner
import com.wateri.core.domain.reminder.SummaryPlanner
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/** Every alarm the app wants armed after a reschedule. */
data class AlarmPlan(val reminders: List<PlannedReminder>, val dayResetAt: Instant, val summary: PlannedSummary?) {
    companion object {
        /** Reminder slots (next occurrence each), the next day start and the next summary, as seen at [now]. */
        fun build(
            settings: ReminderSettings,
            staticReminders: List<Reminder>,
            dayStartAt: LocalTime,
            now: Instant,
            zone: ZoneId,
        ) = AlarmPlan(
            reminders = ReminderPlanner.planUpcoming(settings, staticReminders, now, zone, dayStartAt),
            dayResetAt = DayWindow.nextStart(now, dayStartAt, zone),
            summary = SummaryPlanner.next(settings, now, zone, dayStartAt),
        )
    }
}
