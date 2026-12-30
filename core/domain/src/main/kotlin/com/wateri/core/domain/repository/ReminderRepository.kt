package com.wateri.core.domain.repository

import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import kotlinx.coroutines.flow.Flow

/** Reminder configuration plus the STATIC-type time slots. */
interface ReminderRepository {
    fun observeSettings(): Flow<ReminderSettings>

    suspend fun getSettings(): ReminderSettings

    suspend fun updateSettings(transform: (ReminderSettings) -> ReminderSettings)

    fun observeStaticReminders(): Flow<List<Reminder>>

    suspend fun getStaticReminders(): List<Reminder>

    suspend fun upsertStaticReminder(reminder: Reminder): Long

    suspend fun deleteStaticReminder(id: Long)
}
