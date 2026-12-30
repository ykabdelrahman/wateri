package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.reminder.ReminderDefaults
import com.wateri.core.model.reminder.ReminderPlaceholders
import com.wateri.feature.settings.reminders.MessageDrafts
import org.junit.Test

class MessageDraftsTest {
    @Test
    fun `placeholder goes into an empty draft without a leading space`() {
        assertThat(MessageDrafts.insert("", ReminderPlaceholders.NAME)).isEqualTo("#name ")
    }

    @Test
    fun `placeholder after a word gets its own space`() {
        assertThat(MessageDrafts.insert("Hi", ReminderPlaceholders.NAME)).isEqualTo("Hi #name ")
        assertThat(MessageDrafts.insert("Hi ", ReminderPlaceholders.NAME)).isEqualTo("Hi #name ")
    }

    @Test
    fun `insertion never exceeds the maximum length`() {
        val long = "a".repeat(MessageDrafts.MAX_LENGTH - 3)
        assertThat(MessageDrafts.insert(long, ReminderPlaceholders.DAILY_GOAL)).hasLength(MessageDrafts.MAX_LENGTH)
    }

    @Test
    fun `blank and duplicate messages are not added`() {
        val messages = ReminderDefaults.MESSAGES
        assertThat(MessageDrafts.add(messages, "   ")).isEqualTo(messages)
        assertThat(MessageDrafts.add(messages, "time for another glass of water!")).isEqualTo(messages)
    }

    @Test
    fun `new message takes the next id`() {
        val added = MessageDrafts.add(ReminderDefaults.MESSAGES, "Sip!").last()
        assertThat(added.id).isEqualTo(5L)
        assertThat(added.isActive).isTrue()
    }
}
