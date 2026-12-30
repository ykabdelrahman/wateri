package com.wateri.core.notifications.alarm

import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.common.time.AppClock
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.notifications.diagnostics.REMINDERS
import com.wateri.core.notifications.diagnostics.forLog
import com.wateri.core.notifications.notification.NotificationChannels
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * "Cancel all + reschedule all" like the original (`pj8.a`): every armed slot is cancelled, then each slot's next
 * occurrence (today or tomorrow), the DAY_RESET alarm and the SUMMARY alarm are set. Exact when permitted; reminders
 * use `setAlarmClock` per `ReminderSettings.alarmClockMode` ([ReminderAlarmMode]).
 */
@Singleton
class AlarmReminderScheduler @Inject internal constructor(
    private val reminders: ReminderRepository,
    private val profiles: ProfileRepository,
    private val alarms: AlarmGateway,
    private val ids: ScheduledIdStore,
    private val channels: NotificationChannels,
    private val clock: AppClock,
    private val diagnostics: DiagnosticsLog,
) : ReminderScheduler {
    private val mutex = Mutex()

    override suspend fun rescheduleAll() = mutex.withLock {
        val settings = reminders.getSettings()
        channels.ensureStatic()
        channels.ensureReminder(settings.sound, settings.vibrate)
        val plan = AlarmPlan.build(
            settings = settings,
            staticReminders = reminders.getStaticReminders(),
            dayStartAt = profiles.get().dayStartAt,
            now = clock.now(),
            zone = clock.zone(),
        )
        cancelReminders()
        val exact = alarms.canScheduleExact()
        ids.saveExactAllowed(exact)
        val alarmClockOem = alarms.isAlarmClockOem()
        val mode = ReminderAlarmMode.select(exact, alarmClockOem, settings.alarmClockMode)
        plan.reminders.forEach { alarms.setReminder(it, mode) }
        ids.save(plan.reminders.map { it.id }.toSet())
        alarms.setDayReset(plan.dayResetAt, exact)
        plan.summary?.let { alarms.setSummary(it, exact) } ?: alarms.cancelSummary()
        logPlan(plan, mode, exact, alarmClockOem, settings.alarmClockMode)
    }

    /**
     * Re-arms everything when the exact-alarm grant differs from the last reschedule. Some ROMs reset the grant on
     * boot or never deliver `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`, so this is checked on every app start
     * / resume by [com.wateri.core.notifications.health.ReminderHealthMonitor]. Returns whether it rescheduled.
     */
    suspend fun rescheduleIfPermissionChanged(): Boolean {
        val was = ids.loadExactAllowed()
        val now = alarms.canScheduleExact()
        if (was == now) return false
        diagnostics.info(REMINDERS, "exact-alarm grant changed: was=$was now=$now; rescheduling")
        rescheduleAll()
        return true
    }

    override suspend fun cancelAll() = mutex.withLock {
        cancelReminders()
        alarms.cancelDayReset()
        alarms.cancelSummary()
        diagnostics.info(REMINDERS, "cancelled all alarms")
    }

    /** Ids and times only: when each alarm will fire and how it was armed. */
    private fun logPlan(
        plan: AlarmPlan,
        mode: ReminderAlarmMode,
        exact: Boolean,
        alarmClockOem: Boolean,
        setting: AlarmClockMode,
    ) {
        val zone = clock.zone()
        val slots = plan.reminders.sortedBy { it.at }.joinToString { "${it.id}@${it.at.forLog(zone)}" }
        diagnostics.info(
            REMINDERS,
            "scheduled ${plan.reminders.size} reminders mode=$mode (exactAllowed=$exact alarmClockOem=$alarmClockOem " +
                "setting=$setting) next=[$slots] dayReset=${plan.dayResetAt.forLog(zone)} " +
                "summary=${plan.summary?.at?.forLog(zone) ?: "none"}",
        )
    }

    private fun cancelReminders() {
        ids.load().forEach(alarms::cancelReminder)
        ids.save(emptySet())
    }
}
