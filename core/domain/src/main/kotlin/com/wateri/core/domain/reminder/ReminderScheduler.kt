package com.wateri.core.domain.reminder

/**
 * Platform scheduler for reminder, day-reset and summary alarms.
 * Implemented in `:core:notifications`; called by use cases after any change to logs, profile or reminder settings.
 */
interface ReminderScheduler {
    suspend fun rescheduleAll()

    suspend fun cancelAll()
}
