package com.wateri.core.model.reminder

/**
 * Whether reminders are armed as alarm clocks (`setAlarmClock`), which ROMs that kill or freeze background apps still
 * deliver on time. The cost is a status-bar alarm icon and the reminder showing as the phone's next alarm.
 */
enum class AlarmClockMode {
    /** Only on ROMs known to kill or freeze background apps despite the exact-alarm grant. */
    AUTO,

    /** On every phone. */
    ALWAYS,

    /** Never: plain exact alarms everywhere. */
    NEVER,
}
