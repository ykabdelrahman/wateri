package com.wateri.core.domain.reminder

/**
 * Whether reminders can arrive on time. Exact alarms off means Android may deliver them up to an hour late;
 * battery optimisation on lets aggressive OEM ROMs freeze the app and hold its alarms (see
 * docs/REMINDERS_TESTING.md, "Known OEM limitations").
 */
data class ReminderHealth(
    val exactAlarmsAllowed: Boolean = true,
    val batteryOptimisationIgnored: Boolean = true,
    val notificationsEnabled: Boolean = true,
) {
    /** Reminders still post, but possibly late. */
    val remindersMayBeLate: Boolean get() = !exactAlarmsAllowed || !batteryOptimisationIgnored

    val isHealthy: Boolean get() = notificationsEnabled && !remindersMayBeLate
}
