package com.wateri.core.notifications.alarm

import com.wateri.core.model.reminder.AlarmClockMode

/** How a REMINDER alarm is armed. DAY_RESET and SUMMARY always use exact-or-inexact. */
enum class ReminderAlarmMode {
    /** `setExactAndAllowWhileIdle(RTC_WAKEUP)`: the default. */
    EXACT,

    /**
     * `setAlarmClock`: treated by the system (and by many OEM ROMs) as a user-visible alarm. Costs a status-bar alarm
     * icon and the next reminder time on the lock screen. Used on ROMs that kill or freeze background apps
     * ([AlarmClockOems]), or everywhere when the user chose [AlarmClockMode.ALWAYS].
     */
    ALARM_CLOCK,

    /** `setAndAllowWhileIdle`: no exact-alarm permission, so Android may deliver up to ~1 h late. */
    INEXACT,
    ;

    companion object {
        /** Both exact modes need the exact-alarm grant. */
        fun select(exactAllowed: Boolean, alarmClockOem: Boolean, alarmClockMode: AlarmClockMode) = when {
            !exactAllowed -> INEXACT
            alarmClockMode == AlarmClockMode.ALWAYS -> ALARM_CLOCK
            alarmClockMode == AlarmClockMode.AUTO && alarmClockOem -> ALARM_CLOCK
            else -> EXACT
        }
    }
}
