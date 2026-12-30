package com.wateri.core.notifications

import com.wateri.core.domain.reminder.PlannedReminder
import com.wateri.core.domain.reminder.PlannedSummary
import com.wateri.core.notifications.alarm.AlarmGateway
import com.wateri.core.notifications.alarm.ReminderAlarmMode
import com.wateri.core.notifications.alarm.ScheduledIdStore
import java.time.Instant

/** [reminders] keeps "armed exactly" (exact or alarm clock) per id; [modes] the precise [ReminderAlarmMode]. */
class FakeAlarms(var exactAllowed: Boolean = true, var alarmClockOem: Boolean = false) : AlarmGateway {
    val reminders = mutableMapOf<Int, Pair<PlannedReminder, Boolean>>()
    val modes = mutableMapOf<Int, ReminderAlarmMode>()
    var dayReset: Pair<Instant, Boolean>? = null
    var summary: PlannedSummary? = null
    val cancelled = mutableListOf<Int>()

    override fun canScheduleExact() = exactAllowed

    override fun isAlarmClockOem() = alarmClockOem

    override fun setReminder(reminder: PlannedReminder, mode: ReminderAlarmMode) {
        reminders[reminder.id] = reminder to (mode != ReminderAlarmMode.INEXACT)
        modes[reminder.id] = mode
    }

    override fun cancelReminder(id: Int) {
        cancelled += id
        reminders.remove(id)
        modes.remove(id)
    }

    override fun setDayReset(at: Instant, exact: Boolean) {
        dayReset = at to exact
    }

    override fun cancelDayReset() {
        dayReset = null
    }

    override fun setSummary(summary: PlannedSummary, exact: Boolean) {
        this.summary = summary
    }

    override fun cancelSummary() {
        summary = null
    }
}

class MemoryIds : ScheduledIdStore {
    var ids: Set<Int> = emptySet()
    var exactAllowed: Boolean? = null

    override fun load() = ids

    override fun save(ids: Set<Int>) {
        this.ids = ids
    }

    override fun loadExactAllowed() = exactAllowed

    override fun saveExactAllowed(allowed: Boolean) {
        exactAllowed = allowed
    }
}
