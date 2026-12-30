package com.wateri.core.notifications.permission

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.core.net.toUri

/**
 * "Alarms & reminders" special access (Android 12+). Without it reminders still arrive, but inexactly. After the
 * user grants it the system broadcasts `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`, which re-arms alarms.
 */
object ExactAlarmPermission {
    fun isGranted(context: Context): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    /** Whether asking makes sense at all (only Android 12+ has the toggle). */
    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
    fun isRequestable(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /** Opens this app's "Alarms & reminders" page; null below Android 12. Start with `startActivity`. */
    fun settingsIntent(context: Context): Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${context.packageName}".toUri())
    } else {
        null
    }
}
