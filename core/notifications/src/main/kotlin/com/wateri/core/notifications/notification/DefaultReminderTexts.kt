package com.wateri.core.notifications.notification

import android.content.res.Resources
import androidx.annotation.StringRes
import com.wateri.core.domain.reminder.ReminderMessageFormatter
import com.wateri.core.model.reminder.ReminderDefaults
import com.wateri.core.model.reminder.ReminderMessage
import com.wateri.core.notifications.R

/**
 * The built-in reminder messages in the app language. Settings store the English seed text, so a message
 * still equal to its seed is shown and sent translated; one the user wrote or edited is left alone.
 */
object DefaultReminderTexts {
    private val BY_ID: Map<Long, Int> = mapOf(
        1L to R.string.notifications_message_drink_more,
        2L to R.string.notifications_message_another_glass,
        3L to R.string.notifications_message_stay_hydrated,
        4L to R.string.notifications_message_behind,
    )

    @StringRes
    fun resOf(message: ReminderMessage): Int? {
        if (message.isCustom) return null
        val seed = ReminderDefaults.MESSAGES.firstOrNull { it.id == message.id } ?: return null
        return BY_ID[message.id]?.takeIf { message.text == seed.text }
    }

    /** [template] translated when it is a seed text, including the formatter's fallback. */
    fun template(resources: Resources, template: String): String {
        if (template == ReminderMessageFormatter.FALLBACK_TEXT) {
            return resources.getString(R.string.notifications_message_another_glass)
        }
        val seed = ReminderDefaults.MESSAGES.firstOrNull { it.text == template } ?: return template
        return BY_ID[seed.id]?.let(resources::getString) ?: template
    }

    fun text(resources: Resources, message: ReminderMessage): String =
        resOf(message)?.let(resources::getString) ?: message.text

    fun defaultName(resources: Resources): String = resources.getString(R.string.notifications_default_name)
}
