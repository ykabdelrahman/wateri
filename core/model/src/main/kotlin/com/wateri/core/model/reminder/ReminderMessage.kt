package com.wateri.core.model.reminder

/** A notification text template; may contain [ReminderPlaceholders]. Inactive messages are never picked. */
data class ReminderMessage(val id: Long, val text: String, val isActive: Boolean = true, val isCustom: Boolean = false)
