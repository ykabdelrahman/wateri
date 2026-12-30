package com.wateri.core.notifications.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.domain.reminder.PlannedReminder
import com.wateri.core.domain.reminder.PlannedSummary
import com.wateri.core.notifications.diagnostics.REMINDERS
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject

/**
 * `setExactAndAllowWhileIdle(RTC_WAKEUP)` when exact alarms are allowed, else `setAndAllowWhileIdle`
 * (analysis §1, "Scheduling API"); reminders may instead use `setAlarmClock` ([ReminderAlarmMode]).
 */
internal class AndroidAlarmGateway @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val diagnostics: DiagnosticsLog,
) : AlarmGateway {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    override fun isAlarmClockOem(): Boolean = AlarmClockOems.matches(Build.MANUFACTURER, Build.BRAND)

    override fun setReminder(reminder: PlannedReminder, mode: ReminderAlarmMode) {
        // Marked so the fire-time gate allows the extra lateness of an inexact alarm (ReminderGate.maxLateness).
        val armedInexact = mode == ReminderAlarmMode.INEXACT || !canScheduleExact()
        val operation = ReminderIntents.reminder(context, reminder, armedInexact)
        if (mode == ReminderAlarmMode.ALARM_CLOCK) {
            if (setAlarmClock(reminder.at, operation)) return
            diagnostics.warn(REMINDERS, "setAlarmClock refused for reminder ${reminder.id}; falling back")
        }
        set(reminder.at, operation, exact = mode != ReminderAlarmMode.INEXACT)
    }

    override fun cancelReminder(id: Int) = cancel(ReminderIntents.existingReminder(context, id))

    override fun setDayReset(at: Instant, exact: Boolean) = set(at, ReminderIntents.dayReset(context)!!, exact)

    override fun cancelDayReset() = cancel(ReminderIntents.dayReset(context, create = false))

    override fun setSummary(summary: PlannedSummary, exact: Boolean) =
        set(summary.at, ReminderIntents.summary(context, summary)!!, exact)

    override fun cancelSummary() = cancel(ReminderIntents.summary(context, create = false))

    private fun set(at: Instant, operation: PendingIntent, exact: Boolean) {
        val millis = at.toEpochMilli()
        // Re-checked here (not only via `exact`) so the permission can't be revoked in between, and for lint.
        if (exact && canScheduleExact()) {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, operation)
                return
            } catch (e: SecurityException) {
                // Revoked between the check and the call: fall through to an inexact alarm.
                diagnostics.warn(REMINDERS, "exact alarm refused, armed inexact instead", e)
            }
        }
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, operation)
    }

    /** False when it could not be armed this way (no grant, or revoked in between); the caller falls back. */
    private fun setAlarmClock(at: Instant, operation: PendingIntent): Boolean {
        if (!canScheduleExact()) return false
        return try {
            // The show intent opens the app when the user taps the alarm icon / lock-screen line.
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(at.toEpochMilli(), ReminderIntents.openApp(context)),
                operation,
            )
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun cancel(operation: PendingIntent?) {
        operation ?: return
        alarmManager.cancel(operation)
        operation.cancel()
    }
}
