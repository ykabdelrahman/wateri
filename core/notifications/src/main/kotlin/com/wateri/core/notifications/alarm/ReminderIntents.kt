package com.wateri.core.notifications.alarm

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.wateri.core.domain.reminder.PlannedReminder
import com.wateri.core.domain.reminder.PlannedSummary
import com.wateri.core.domain.reminder.SummaryPlanner
import com.wateri.core.model.platform.WateriActions
import com.wateri.core.notifications.receiver.DayResetReceiver
import com.wateri.core.notifications.receiver.QuickLogReceiver
import com.wateri.core.notifications.receiver.ReminderAlarmReceiver
import com.wateri.core.notifications.receiver.SummaryReceiver
import java.time.Instant
import java.time.LocalDate

/** Actions, extras and PendingIntents shared by the scheduler, the receivers and adb testing. */
object ReminderIntents {
    const val ACTION_REMINDER = "com.wateri.action.REMINDER"
    const val ACTION_DAY_RESET = "com.wateri.action.DAY_RESET"
    const val ACTION_SUMMARY = "com.wateri.action.SUMMARY"
    const val ACTION_QUICK_LOG = "com.wateri.action.QUICK_LOG"

    /** Sent (package-local) after a notification quick-log so widgets / open screens can refresh. */
    const val ACTION_DRINK_LOGGED = WateriActions.DRINK_LOGGED

    const val EXTRA_PLANNED_ID = "plannedId"
    const val EXTRA_CHECKPOINT_PERCENT = "checkpointPercent"
    const val EXTRA_SCHEDULED_AT = "scheduledAt"
    const val EXTRA_PLAN_DAY = "planDay"

    /** True when the reminder was armed without an exact alarm, so it gets the larger lateness allowance. */
    const val EXTRA_ARMED_INEXACT = "armedInexact"
    const val EXTRA_CUP_ID = "cupId"
    const val EXTRA_NOTIFICATION_ID = "notificationId"

    /** The original's day-reset request code. */
    const val DAY_RESET_REQUEST_CODE = 920_115

    private const val FLAGS = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    private const val NO_CREATE = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE

    fun reminderIntent(context: Context, reminder: PlannedReminder, armedInexact: Boolean = false): Intent =
        Intent(context, ReminderAlarmReceiver::class.java).setAction(ACTION_REMINDER)
            .putExtra(EXTRA_PLANNED_ID, reminder.id)
            .putExtra(EXTRA_CHECKPOINT_PERCENT, reminder.checkpointPercent ?: NO_CHECKPOINT)
            .putExtra(EXTRA_SCHEDULED_AT, reminder.at.toEpochMilli())
            .putExtra(EXTRA_PLAN_DAY, reminder.day.toEpochDay())
            .putExtra(EXTRA_ARMED_INEXACT, armedInexact)

    /** Whether [reminderIntent] marked the alarm as armed inexactly; false for hand-made (adb) intents. */
    fun armedInexact(intent: Intent): Boolean = intent.getBooleanExtra(EXTRA_ARMED_INEXACT, false)

    /**
     * Reads a reminder back from [reminderIntent] extras; null when they are missing. [dayOf] supplies the plan day
     * for hand-made intents (adb) that carry no `planDay`.
     */
    fun parseReminder(intent: Intent, dayOf: (Instant) -> LocalDate): PlannedReminder? {
        if (!intent.hasExtra(EXTRA_PLANNED_ID) || !intent.hasExtra(EXTRA_SCHEDULED_AT)) return null
        val at = Instant.ofEpochMilli(intent.getLongExtra(EXTRA_SCHEDULED_AT, 0))
        return PlannedReminder(
            id = intent.getIntExtra(EXTRA_PLANNED_ID, 0),
            at = at,
            checkpointPercent = intent.getIntExtra(EXTRA_CHECKPOINT_PERCENT, NO_CHECKPOINT).takeIf { it in 1..100 },
            day = planDay(intent) ?: dayOf(at),
        )
    }

    fun planDay(intent: Intent): LocalDate? =
        if (intent.hasExtra(EXTRA_PLAN_DAY)) LocalDate.ofEpochDay(intent.getLongExtra(EXTRA_PLAN_DAY, 0)) else null

    fun reminder(context: Context, reminder: PlannedReminder, armedInexact: Boolean = false): PendingIntent =
        PendingIntent.getBroadcast(context, reminder.id, reminderIntent(context, reminder, armedInexact), FLAGS)

    fun existingReminder(context: Context, id: Int): PendingIntent? = PendingIntent.getBroadcast(
        context,
        id,
        Intent(context, ReminderAlarmReceiver::class.java).setAction(ACTION_REMINDER),
        NO_CREATE,
    )

    fun dayReset(context: Context, create: Boolean = true): PendingIntent? = PendingIntent.getBroadcast(
        context,
        DAY_RESET_REQUEST_CODE,
        Intent(context, DayResetReceiver::class.java).setAction(ACTION_DAY_RESET),
        if (create) FLAGS else NO_CREATE,
    )

    fun summary(context: Context, summary: PlannedSummary? = null, create: Boolean = true): PendingIntent? {
        val intent = Intent(context, SummaryReceiver::class.java).setAction(ACTION_SUMMARY)
        summary?.let { intent.putExtra(EXTRA_PLAN_DAY, it.day.toEpochDay()) }
        return PendingIntent.getBroadcast(
            context,
            SummaryPlanner.REQUEST_CODE,
            intent,
            if (create) FLAGS else NO_CREATE,
        )
    }

    /** One quick-log button; the request code keeps the three buttons' PendingIntents distinct. */
    fun quickLog(context: Context, cupId: Long, notificationId: Int, slot: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            QUICK_LOG_REQUEST_BASE + slot,
            Intent(context, QuickLogReceiver::class.java).setAction(ACTION_QUICK_LOG)
                .putExtra(EXTRA_CUP_ID, cupId)
                .putExtra(EXTRA_NOTIFICATION_ID, notificationId),
            FLAGS,
        )

    /** Opens the app's launcher activity (`:app` owns it, so it is looked up rather than referenced). */
    fun openApp(context: Context): PendingIntent? {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(context, OPEN_APP_REQUEST_CODE, launch, FLAGS)
    }

    private const val NO_CHECKPOINT = -1
    private const val QUICK_LOG_REQUEST_BASE = 930_000
    private const val OPEN_APP_REQUEST_CODE = 930_100
}
