package com.wateri.core.notifications.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.notifications.alarm.ReminderIntents
import com.wateri.core.notifications.notification.ReminderFireHandler
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** `com.wateri.action.SUMMARY` at the reminder window's end: "You reached X % today (Y of Z)", then re-arm. */
@AndroidEntryPoint
class SummaryReceiver : BroadcastReceiver() {
    @Inject lateinit var handler: ReminderFireHandler

    @Inject lateinit var scheduler: ReminderScheduler

    @Inject lateinit var diagnostics: DiagnosticsLog

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderIntents.ACTION_SUMMARY) return
        launchAsync(diagnostics, "summary") {
            handler.onSummary(ReminderIntents.planDay(intent))
            scheduler.rescheduleAll()
        }
    }
}
