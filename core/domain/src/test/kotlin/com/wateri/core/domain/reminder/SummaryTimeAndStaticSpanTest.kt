package com.wateri.core.domain.reminder

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.testing.TEST_ZONE
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderType
import org.junit.Test

/** The summary's own time and the `#requiredpercent` span of fixed-time (STATIC) reminders. */
class SummaryTimeAndStaticSpanTest {
    private val settings = ReminderSettings(start = time("08:00"), end = time("20:00"))

    @Test
    fun `summary time overrides the window end`() {
        val summary = SummaryPlanner.planDay(settings.copy(summaryTime = time("21:30")), WEDNESDAY, TEST_ZONE)
        assertThat(summary?.at?.local()).isEqualTo("2026-10-21T21:30")
    }

    @Test
    fun `summary without its own time follows the end`() {
        assertThat(settings.summaryAt).isEqualTo(time("20:00"))
        assertThat(settings.copy(end = time("22:00")).summaryAt).isEqualTo(time("22:00"))
    }

    @Test
    fun `summary time after midnight reports the day before`() {
        val summary = SummaryPlanner.next(
            settings.copy(summaryTime = time("00:30")),
            instantAt("2026-10-21T23:00"),
            TEST_ZONE,
        )
        assertThat(summary?.at?.local()).isEqualTo("2026-10-22T00:30")
        assertThat(summary?.day).isEqualTo(WEDNESDAY)
    }

    @Test
    fun `static required percent spans the first to the last enabled slot`() {
        val slots = listOf(slot(1, "09:00"), slot(2, "13:00"), slot(3, "21:00"), slot(4, "23:00", enabled = false))
        fun at(now: String) = requiredAt(now, slots)
        assertThat(at("2026-10-21T08:30")).isEqualTo(0)
        assertThat(at("2026-10-21T15:00")).isEqualTo(50)
        // The hidden 08:00-20:00 window would already say 100 here.
        assertThat(at("2026-10-21T20:00")).isEqualTo(92)
        assertThat(at("2026-10-21T21:00")).isEqualTo(100)
    }

    @Test
    fun `static slots after midnight count as the end of the app day`() {
        val slots = listOf(slot(1, "01:00"), slot(2, "17:00"))
        val now = instantAt("2026-10-21T21:00")
        val percent = RequiredPercent.at(now, planned(), settings, TEST_ZONE, time("04:00"), slots)
        // 17:00 -> 01:00 next calendar day: 4 of 8 hours.
        assertThat(percent).isEqualTo(50)
    }

    @Test
    fun `static with fewer than two enabled slots falls back to the window`() {
        val one = listOf(slot(1, "09:00"), slot(2, "18:00", enabled = false))
        val now = instantAt("2026-10-21T14:00")
        assertThat(RequiredPercent.at(now, planned(), settings, TEST_ZONE, staticReminders = one)).isEqualTo(50)
        assertThat(RequiredPercent.at(now, planned(), settings, TEST_ZONE, staticReminders = emptyList()))
            .isEqualTo(50)
    }

    @Test
    fun `interval ignores the static slots`() {
        val slots = listOf(slot(1, "13:00"), slot(2, "15:00"))
        val interval = settings.copy(type = ReminderType.INTERVAL)
        val now = instantAt("2026-10-21T14:00")
        assertThat(RequiredPercent.at(now, planned(), interval, TEST_ZONE, staticReminders = slots)).isEqualTo(50)
    }

    private fun requiredAt(now: String, slots: List<Reminder>) =
        RequiredPercent.at(instantAt(now), planned(), settings, TEST_ZONE, staticReminders = slots)

    private fun slot(id: Long, at: String, enabled: Boolean = true) = Reminder(id, time(at), enabled, isDefault = true)
}
