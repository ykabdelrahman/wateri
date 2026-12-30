package com.wateri.feature.settings.reminders

import com.wateri.core.model.reminder.ReminderMessage

/** Pure helpers for the notification-message editor. */
internal object MessageDrafts {
    const val MAX_LENGTH = 120

    /** Appends [token] as its own word: a space before it unless the text is empty or already ends in one. */
    fun insert(text: String, token: String): String {
        val separator = if (text.isEmpty() || text.last().isWhitespace()) "" else " "
        return (text + separator + token + " ").take(MAX_LENGTH)
    }

    /** [messages] plus a new active custom message; blank or duplicate text is ignored. */
    fun add(messages: List<ReminderMessage>, text: String): List<ReminderMessage> {
        val clean = text.trim().replace(Regex("\\s+"), " ").take(MAX_LENGTH)
        if (clean.isEmpty() || messages.any { it.text.equals(clean, ignoreCase = true) }) return messages
        val id = (messages.maxOfOrNull { it.id } ?: 0L) + 1
        return messages + ReminderMessage(id = id, text = clean, isActive = true, isCustom = true)
    }

    fun toggle(messages: List<ReminderMessage>, id: Long): List<ReminderMessage> =
        messages.map { if (it.id == id) it.copy(isActive = !it.isActive) else it }

    /** Only custom messages can be deleted; built-in ones are switched off instead. */
    fun delete(messages: List<ReminderMessage>, id: Long): List<ReminderMessage> =
        messages.filterNot { it.id == id && it.isCustom }
}
