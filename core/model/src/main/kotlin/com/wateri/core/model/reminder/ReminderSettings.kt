package com.wateri.core.model.reminder

import java.time.DayOfWeek
import java.time.LocalTime

/**
 * Shared reminder configuration for all [ReminderType]s.
 * [snoozeAfterLogMinutes] = null disables "skip reminders for N minutes after a log".
 * [sound] is the reminder notification sound and [vibrate] whether reminders vibrate; together they pick the
 * reminder notification channel, because Android fixes a channel's sound and vibration once it exists.
 * [alarmClockMode] picks when reminders are armed as alarm clocks (see [AlarmClockMode]).
 * [summaryTime] is when the daily summary is sent; null (never chosen) means the window's [end], see [summaryAt].
 */
data class ReminderSettings(
    val isEnabled: Boolean = true,
    val type: ReminderType = ReminderType.STATIC,
    val start: LocalTime = LocalTime.of(8, 0),
    val end: LocalTime = LocalTime.of(19, 0),
    val intervalMinutes: Int = DEFAULT_INTERVAL_MINUTES,
    val weekDays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val stopAtGoal: Boolean = false,
    val snoozeAfterLogMinutes: Int? = DEFAULT_SNOOZE_AFTER_LOG_MINUTES,
    val summaryEnabled: Boolean = true,
    val summaryTime: LocalTime? = null,
    val messages: List<ReminderMessage> = ReminderDefaults.MESSAGES,
    val sound: ReminderSound = ReminderSound.DEFAULT,
    val vibrate: Boolean = true,
    val alarmClockMode: AlarmClockMode = AlarmClockMode.AUTO,
) {
    init {
        require(intervalMinutes in ALLOWED_INTERVAL_MINUTES) {
            "intervalMinutes must be one of $ALLOWED_INTERVAL_MINUTES, was $intervalMinutes"
        }
        require(snoozeAfterLogMinutes == null || snoozeAfterLogMinutes > 0) {
            "snoozeAfterLogMinutes must be positive or null"
        }
    }

    /** The daily summary's time of day: the user's own [summaryTime], else the reminder window's [end]. */
    val summaryAt: LocalTime get() = summaryTime ?: end

    companion object {
        val ALLOWED_INTERVAL_MINUTES = listOf(15, 30, 45, 60, 90)
        const val DEFAULT_INTERVAL_MINUTES = 60
        const val DEFAULT_SNOOZE_AFTER_LOG_MINUTES = 30
    }
}
