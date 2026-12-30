package com.wateri.core.domain.reminder

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.testing.TEST_ZONE
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.reminder.ReminderDefaults
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Test

class ReminderPlannerTest {
    private val statics = listOf(
        staticReminder(3, "11:00"),
        staticReminder(1, "08:00"),
        staticReminder(2, "09:30", enabled = false),
    )

    private fun plan(settings: ReminderSettings, dayStartAt: LocalTime = LocalTime.MIDNIGHT) =
        ReminderPlanner.planDay(settings, statics, WEDNESDAY, TEST_ZONE, dayStartAt)

    @Test
    fun `static plans each enabled reminder today sorted by time with reminder ids`() {
        val result = plan(ReminderSettings())
        assertThat(result.localTimes()).containsExactly("2026-10-21T08:00", "2026-10-21T11:00").inOrder()
        assertThat(result.map { it.id }).containsExactly(1, 3).inOrder()
        assertThat(result.all { it.checkpointPercent == null && it.day == WEDNESDAY }).isTrue()
    }

    @Test
    fun `default static slots plan eight reminders`() {
        val defaults = ReminderDefaults.STATIC_TIMES.mapIndexed { i, t -> staticReminder(i + 1L, t.toString()) }
        val result = ReminderPlanner.planDay(ReminderSettings(), defaults, WEDNESDAY, TEST_ZONE)
        assertThat(result).hasSize(8)
        assertThat(result.last().at.local()).isEqualTo("2026-10-21T18:30")
    }

    @Test
    fun `master toggle off plans nothing`() {
        assertThat(plan(ReminderSettings(isEnabled = false))).isEmpty()
        assertThat(plan(ReminderSettings(isEnabled = false, type = ReminderType.INTERVAL))).isEmpty()
    }

    @Test
    fun `days outside weekDays plan nothing`() {
        val weekend = ReminderSettings(weekDays = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY))
        assertThat(plan(weekend)).isEmpty()
        assertThat(plan(weekend.copy(type = ReminderType.WATER_LEVEL))).isEmpty()
        assertThat(plan(ReminderSettings(weekDays = setOf(DayOfWeek.WEDNESDAY)))).hasSize(2)
    }

    @Test
    fun `static times before a late day start fall on the next calendar date`() {
        val late = listOf(staticReminder(1, "01:00"), staticReminder(2, "08:00"))
        val result = ReminderPlanner.planDay(ReminderSettings(), late, WEDNESDAY, TEST_ZONE, time("03:00"))
        assertThat(result.localTimes()).containsExactly("2026-10-21T08:00", "2026-10-22T01:00").inOrder()
    }

    @Test
    fun `interval runs from start to end inclusive with stable ids`() {
        val settings = ReminderSettings(type = ReminderType.INTERVAL, start = time("08:00"), end = time("11:00"))
        val result = plan(settings)
        assertThat(result.localTimes())
            .containsExactly("2026-10-21T08:00", "2026-10-21T09:00", "2026-10-21T10:00", "2026-10-21T11:00")
            .inOrder()
        assertThat(result.map { it.id }).containsExactly(100_000, 100_001, 100_002, 100_003).inOrder()
        assertThat(plan(settings).map { it.id }).isEqualTo(result.map { it.id })
    }

    @Test
    fun `interval default window plans twelve hourly slots`() {
        assertThat(plan(ReminderSettings(type = ReminderType.INTERVAL))).hasSize(12)
    }

    @Test
    fun `interval stops at the last slot not after end`() {
        val settings = ReminderSettings(
            type = ReminderType.INTERVAL,
            start = time("08:00"),
            end = time("09:40"),
            intervalMinutes = 45,
        )
        assertThat(plan(settings).localTimes())
            .containsExactly("2026-10-21T08:00", "2026-10-21T08:45", "2026-10-21T09:30").inOrder()
    }

    @Test
    fun `interval end before start wraps past midnight`() {
        val settings = ReminderSettings(
            type = ReminderType.INTERVAL,
            start = time("22:00"),
            end = time("01:00"),
            intervalMinutes = 90,
        )
        assertThat(plan(settings).localTimes())
            .containsExactly("2026-10-21T22:00", "2026-10-21T23:30", "2026-10-22T01:00").inOrder()
    }

    @Test
    fun `interval with end equal to start covers one full day without a duplicate`() {
        val settings = ReminderSettings(
            type = ReminderType.INTERVAL,
            start = time("08:00"),
            end = time("08:00"),
            intervalMinutes = 90,
        )
        val result = plan(settings)
        assertThat(result).hasSize(16)
        assertThat(result.last().at.local()).isEqualTo("2026-10-22T06:30")
    }

    @Test
    fun `water level spreads eight checkpoints evenly from start to end`() {
        val settings = ReminderSettings(type = ReminderType.WATER_LEVEL, start = time("08:00"), end = time("22:00"))
        val result = plan(settings)
        assertThat(result.map { it.checkpointPercent }).containsExactly(15, 30, 40, 50, 60, 75, 90, 100).inOrder()
        assertThat(result.localTimes()).containsExactly(
            "2026-10-21T08:00",
            "2026-10-21T10:00",
            "2026-10-21T12:00",
            "2026-10-21T14:00",
            "2026-10-21T16:00",
            "2026-10-21T18:00",
            "2026-10-21T20:00",
            "2026-10-21T22:00",
        ).inOrder()
        assertThat(result.map { it.id }).isEqualTo((200_000..200_007).toList())
    }

    @Test
    fun `water level uses whole-minute steps like the original`() {
        val result = plan(ReminderSettings(type = ReminderType.WATER_LEVEL))
        assertThat(result.localTimes()).containsExactly(
            "2026-10-21T08:00",
            "2026-10-21T09:34",
            "2026-10-21T11:08",
            "2026-10-21T12:42",
            "2026-10-21T14:16",
            "2026-10-21T15:50",
            "2026-10-21T17:24",
            "2026-10-21T18:58",
        ).inOrder()
    }

    @Test
    fun `water level window may wrap past midnight`() {
        val settings = ReminderSettings(type = ReminderType.WATER_LEVEL, start = time("20:00"), end = time("03:00"))
        val result = plan(settings)
        assertThat(result.first().at.local()).isEqualTo("2026-10-21T20:00")
        assertThat(result[1].at.local()).isEqualTo("2026-10-21T21:00")
        assertThat(result.last().at.local()).isEqualTo("2026-10-22T03:00")
    }

    @Test
    fun `upcoming keeps future slots today and rolls passed ones to tomorrow`() {
        val result = ReminderPlanner.planUpcoming(ReminderSettings(), statics, instantAt("2026-10-21T09:00"), TEST_ZONE)
        assertThat(result.localTimes()).containsExactly("2026-10-21T11:00", "2026-10-22T08:00").inOrder()
        assertThat(result.map { it.day }).containsExactly(WEDNESDAY, WEDNESDAY.plusDays(1)).inOrder()
    }

    @Test
    fun `upcoming excludes a slot exactly at now`() {
        val result = ReminderPlanner.planUpcoming(ReminderSettings(), statics, instantAt("2026-10-21T11:00"), TEST_ZONE)
        assertThat(result.localTimes()).containsExactly("2026-10-22T08:00", "2026-10-22T11:00").inOrder()
    }

    @Test
    fun `upcoming skips a disabled tomorrow`() {
        val settings = ReminderSettings(weekDays = setOf(DayOfWeek.WEDNESDAY))
        val result = ReminderPlanner.planUpcoming(settings, statics, instantAt("2026-10-21T09:00"), TEST_ZONE)
        assertThat(result.localTimes()).containsExactly("2026-10-21T11:00")
    }

    @Test
    fun `upcoming keeps yesterday's slots that wrap past midnight`() {
        val settings = ReminderSettings(type = ReminderType.INTERVAL, start = time("22:00"), end = time("02:00"))
        val result = ReminderPlanner.planUpcoming(settings, statics, instantAt("2026-10-22T00:30"), TEST_ZONE)
        assertThat(result.first().at.local()).isEqualTo("2026-10-22T01:00")
        assertThat(result.first().day).isEqualTo(WEDNESDAY)
        assertThat(result.map { it.id }.toSet()).hasSize(result.size)
    }

    @Test
    fun `upcoming uses the app day when before a late day start`() {
        val settings = ReminderSettings(type = ReminderType.INTERVAL, start = time("22:00"), end = time("02:00"))
        val now = instantAt("2026-10-22T00:30")
        val result = ReminderPlanner.planUpcoming(settings, statics, now, TEST_ZONE, time("03:00"))
        assertThat(result.first().at.local()).isEqualTo("2026-10-22T01:00")
        assertThat(result.first().day).isEqualTo(WEDNESDAY)
    }

    @Test
    fun `slots in a spring-forward gap shift forward and are not duplicated`() {
        val zone = ZoneId.of("America/New_York")
        val settings = ReminderSettings(type = ReminderType.INTERVAL, start = time("01:00"), end = time("04:00"))
        val result = ReminderPlanner.planDay(settings, emptyList(), LocalDate.of(2026, 3, 8), zone)
        assertThat(result.map { it.at.atZone(zone).toLocalTime().toString() })
            .containsExactly("01:00", "03:00", "04:00").inOrder()
    }
}
