package com.wateri.core.notifications.alarm

import com.wateri.core.domain.reminder.PlannedReminder
import com.wateri.core.domain.reminder.PlannedSummary
import java.time.Instant

/** The AlarmManager operations the scheduler needs; [AndroidAlarmGateway] is the real one. */
interface AlarmGateway {
    /** True when exact alarms are allowed (always below Android 12). */
    fun canScheduleExact(): Boolean

    /** True on ROMs that need `setAlarmClock` for on-time reminders ([AlarmClockOems]). */
    fun isAlarmClockOem(): Boolean

    fun setReminder(reminder: PlannedReminder, mode: ReminderAlarmMode)

    fun cancelReminder(id: Int)

    fun setDayReset(at: Instant, exact: Boolean)

    fun cancelDayReset()

    fun setSummary(summary: PlannedSummary, exact: Boolean)

    fun cancelSummary()
}

/**
 * Remembers which reminder request codes are armed, so a reschedule can cancel slots that disappeared, and whether
 * they were armed exactly, so a changed exact-alarm grant can be noticed without the system broadcast.
 */
interface ScheduledIdStore {
    fun load(): Set<Int>

    fun save(ids: Set<Int>)

    /** `canScheduleExactAlarms()` at the last reschedule; null before the first one. */
    fun loadExactAllowed(): Boolean?

    fun saveExactAllowed(allowed: Boolean)
}
