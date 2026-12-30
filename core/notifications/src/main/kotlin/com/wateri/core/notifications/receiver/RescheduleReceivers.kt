package com.wateri.core.notifications.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.notifications.alarm.ReminderIntents
import com.wateri.core.notifications.diagnostics.REMINDERS
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** `com.wateri.action.DAY_RESET` at `Profile.dayStartAt`: the new day gets a fresh plan. */
@AndroidEntryPoint
class DayResetReceiver : BroadcastReceiver() {
    @Inject lateinit var scheduler: ReminderScheduler

    @Inject lateinit var diagnostics: DiagnosticsLog

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderIntents.ACTION_DAY_RESET) return
        launchAsync(diagnostics, "day reset") {
            diagnostics.info(REMINDERS, "day reset: rescheduling")
            scheduler.rescheduleAll()
        }
    }
}

/** Reboot, app update and exact-alarm permission changes drop or invalidate alarms: re-arm everything. */
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    @Inject lateinit var scheduler: ReminderScheduler

    @Inject lateinit var diagnostics: DiagnosticsLog

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in ACTIONS) return
        launchAsync(diagnostics, "boot ${intent.action}") {
            diagnostics.info(REMINDERS, "${intent.action}: rescheduling")
            scheduler.rescheduleAll()
        }
    }

    private companion object {
        val ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            // AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED (API 31); only ever sent on 31+.
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
        )
    }
}

/** Clock, time-zone or date changes move every local reminder time: re-plan. */
@AndroidEntryPoint
class TimeChangeReceiver : BroadcastReceiver() {
    @Inject lateinit var scheduler: ReminderScheduler

    @Inject lateinit var diagnostics: DiagnosticsLog

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in ACTIONS) return
        launchAsync(diagnostics, "time ${intent.action}") {
            diagnostics.info(REMINDERS, "${intent.action}: rescheduling")
            scheduler.rescheduleAll()
        }
    }

    private companion object {
        val ACTIONS = setOf(Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_DATE_CHANGED)
    }
}
