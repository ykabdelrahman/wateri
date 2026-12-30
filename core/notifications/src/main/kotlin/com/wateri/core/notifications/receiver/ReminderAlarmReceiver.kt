package com.wateri.core.notifications.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.common.time.AppClock
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.notifications.alarm.ReminderIntents
import com.wateri.core.notifications.diagnostics.REMINDERS
import com.wateri.core.notifications.notification.ReminderFireHandler
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * `com.wateri.action.REMINDER`: applies the fire-time gate, posts the reminder, then re-arms (the slot's next
 * occurrence is tomorrow's).
 */
@AndroidEntryPoint
class ReminderAlarmReceiver : BroadcastReceiver() {
    @Inject lateinit var handler: ReminderFireHandler

    @Inject lateinit var scheduler: ReminderScheduler

    @Inject lateinit var profiles: ProfileRepository

    @Inject lateinit var clock: AppClock

    @Inject lateinit var diagnostics: DiagnosticsLog

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderIntents.ACTION_REMINDER) return
        launchAsync(diagnostics, "reminder") {
            val dayStartAt = profiles.get().dayStartAt
            val planned = ReminderIntents.parseReminder(intent) { DayWindow.dayOf(it, dayStartAt, clock.zone()) }
            if (planned != null) {
                handler.onReminder(planned, armedInexact = ReminderIntents.armedInexact(intent))
            } else {
                diagnostics.warn(REMINDERS, "reminder intent without plannedId/scheduledAt ignored")
            }
            scheduler.rescheduleAll()
        }
    }
}
