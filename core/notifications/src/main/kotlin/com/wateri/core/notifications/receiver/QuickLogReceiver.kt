package com.wateri.core.notifications.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.domain.reminder.QuickLogHandler
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.notifications.alarm.ReminderIntents
import com.wateri.core.notifications.diagnostics.REMINDERS
import com.wateri.core.notifications.notification.NotificationPoster
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * A reminder's cup button (`com.wateri.action.QUICK_LOG`, extras `cupId`, `notificationId`): logs the cup through
 * [QuickLogHandler] (which also re-plans reminders and, when the setting is on, posts "Achievement unlocked" for
 * what the drink unlocked), dismisses the notification, plays the pour sound when sounds are on, and broadcasts
 * [ReminderIntents.ACTION_DRINK_LOGGED] inside the app for widgets.
 */
@AndroidEntryPoint
class QuickLogReceiver : BroadcastReceiver() {
    @Inject lateinit var quickLog: QuickLogHandler

    @Inject lateinit var settings: SettingsRepository

    @Inject lateinit var poster: NotificationPoster

    @Inject lateinit var diagnostics: DiagnosticsLog

    @Inject lateinit var sound: QuickLogSound

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderIntents.ACTION_QUICK_LOG) return
        val cupId = intent.getLongExtra(ReminderIntents.EXTRA_CUP_ID, NO_CUP)
        val notificationId = intent.getIntExtra(ReminderIntents.EXTRA_NOTIFICATION_ID, NO_NOTIFICATION)
        if (notificationId != NO_NOTIFICATION) poster.cancel(notificationId)
        if (cupId == NO_CUP) return
        val app = context.applicationContext
        launchAsync(diagnostics, "quick log") {
            quickLog.logCup(cupId, DrinkLogSource.NOTIFICATION)
            diagnostics.info(REMINDERS, "quick log cup $cupId from notification $notificationId")
            if (settings.get().soundsEnabled) sound.play()
            app.sendBroadcast(Intent(ReminderIntents.ACTION_DRINK_LOGGED).setPackage(app.packageName))
        }
    }

    private companion object {
        const val NO_CUP = -1L
        const val NO_NOTIFICATION = -1
    }
}
