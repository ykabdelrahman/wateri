package com.wateri.core.notifications.health

import android.content.Context
import com.wateri.core.domain.reminder.ReminderHealth
import com.wateri.core.notifications.permission.BatteryOptimisation
import com.wateri.core.notifications.permission.ExactAlarmPermission
import com.wateri.core.notifications.permission.NotificationPermission
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Reads the current [ReminderHealth]; faked in tests. */
interface ReminderHealthProbe {
    fun current(): ReminderHealth
}

internal class AndroidReminderHealthProbe @Inject constructor(@ApplicationContext private val context: Context) :
    ReminderHealthProbe {
    override fun current() = ReminderHealth(
        exactAlarmsAllowed = ExactAlarmPermission.isGranted(context),
        batteryOptimisationIgnored = BatteryOptimisation.isIgnoring(context),
        notificationsEnabled = NotificationPermission.isGranted(context),
    )
}
