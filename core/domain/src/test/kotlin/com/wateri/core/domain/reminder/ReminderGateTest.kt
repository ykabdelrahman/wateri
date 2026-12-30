package com.wateri.core.domain.reminder

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.reminder.ReminderGate.Reason
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderType
import com.wateri.core.model.reminder.WeekDayPreset
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import org.junit.Test

class ReminderGateTest {
    private val noSnooze = ReminderSettings(snoozeAfterLogMinutes = null)

    private fun decide(
        now: String = "2026-10-21T10:00",
        reminder: PlannedReminder = planned(),
        settings: ReminderSettings = noSnooze,
        progress: Double = 20.0,
        lastLog: Instant? = null,
    ) = ReminderGate.shouldFire(instantAt(now), reminder, settings, progress, lastLog)

    @Test
    fun `fires on time when nothing blocks it`() {
        assertThat(decide()).isEqualTo(ReminderGate.Decision(fire = true, reason = Reason.FIRE))
    }

    @Test
    fun `fires up to just under sixty minutes late`() {
        assertThat(decide(now = "2026-10-21T10:59:59").fire).isTrue()
    }

    @Test
    fun `drops alarms sixty minutes late or more`() {
        assertThat(decide(now = "2026-10-21T11:00").reason).isEqualTo(Reason.TOO_LATE)
        assertThat(decide(now = "2026-10-21T15:00").reason).isEqualTo(Reason.TOO_LATE)
    }

    @Test
    fun `inexactly armed reminders get a two hour allowance`() {
        fun inexact(now: String) = ReminderGate.shouldFire(
            instantAt(now),
            planned(),
            noSnooze,
            20.0,
            null,
            maxLateness = ReminderGate.maxLateness(armedInexact = true),
        )
        assertThat(inexact("2026-10-21T11:30").fire).isTrue()
        assertThat(inexact("2026-10-21T11:59:59").fire).isTrue()
        assertThat(inexact("2026-10-21T12:00").reason).isEqualTo(Reason.TOO_LATE)
        assertThat(ReminderGate.maxLateness(armedInexact = false)).isEqualTo(ReminderGate.MAX_LATENESS)
    }

    @Test
    fun `an early delivery still fires`() {
        assertThat(decide(now = "2026-10-21T09:58").fire).isTrue()
    }

    @Test
    fun `master toggle off blocks`() {
        assertThat(decide(settings = noSnooze.copy(isEnabled = false)).reason).isEqualTo(Reason.DISABLED)
    }

    @Test
    fun `weekday of the planned day must be included`() {
        val settings = noSnooze.copy(weekDays = setOf(DayOfWeek.MONDAY))
        assertThat(decide(settings = settings).reason).isEqualTo(Reason.WEEKDAY_EXCLUDED)
    }

    @Test
    fun `an Arabic-region Weekends preset fires on Friday and Saturday, not Sunday`() {
        // The weekend LocaleWeek gives ar-JO; the preset is stored as this explicit set.
        val weekend = WeekDayPreset.WEEKENDS.days(setOf(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY))
        val settings = noSnooze.copy(weekDays = weekend)

        fun on(date: String) = decide("${date}T10:00", planned("${date}T10:00", day = LocalDate.parse(date)), settings)
        assertThat(on("2026-10-23").fire).isTrue() // Friday
        assertThat(on("2026-10-24").fire).isTrue() // Saturday
        assertThat(on("2026-10-25").reason).isEqualTo(Reason.WEEKDAY_EXCLUDED) // Sunday
    }

    @Test
    fun `weekday uses the plan day even after midnight`() {
        val settings = noSnooze.copy(weekDays = setOf(DayOfWeek.WEDNESDAY))
        val afterMidnight = planned(at = "2026-10-22T00:30", day = WEDNESDAY)
        assertThat(decide(now = "2026-10-22T00:30", reminder = afterMidnight, settings = settings).fire).isTrue()
    }

    @Test
    fun `stop at goal blocks at or above one hundred percent`() {
        val settings = noSnooze.copy(stopAtGoal = true)
        assertThat(decide(settings = settings, progress = 100.0).reason).isEqualTo(Reason.GOAL_REACHED)
        assertThat(decide(settings = settings, progress = 140.0).reason).isEqualTo(Reason.GOAL_REACHED)
        assertThat(decide(settings = settings, progress = 99.9).fire).isTrue()
    }

    @Test
    fun `reaching the goal does not block when stop at goal is off`() {
        assertThat(decide(progress = 150.0).fire).isTrue()
    }

    @Test
    fun `snooze blocks within the window after a log`() {
        val settings = ReminderSettings(snoozeAfterLogMinutes = 30)
        val reason = decide(settings = settings, lastLog = instantAt("2026-10-21T09:31")).reason
        assertThat(reason).isEqualTo(Reason.SNOOZED_AFTER_LOG)
    }

    @Test
    fun `snooze ends exactly at the configured minutes`() {
        val settings = ReminderSettings(snoozeAfterLogMinutes = 30)
        assertThat(decide(settings = settings, lastLog = instantAt("2026-10-21T09:30")).fire).isTrue()
    }

    @Test
    fun `snooze is ignored without a log or when disabled`() {
        assertThat(decide(settings = ReminderSettings(snoozeAfterLogMinutes = 30), lastLog = null).fire).isTrue()
        assertThat(decide(lastLog = instantAt("2026-10-21T09:59")).fire).isTrue()
    }

    @Test
    fun `water level checkpoint is skipped once reached`() {
        val settings = noSnooze.copy(type = ReminderType.WATER_LEVEL)
        val checkpoint = planned(checkpointPercent = 40)
        assertThat(decide(reminder = checkpoint, settings = settings, progress = 40.0).reason)
            .isEqualTo(Reason.CHECKPOINT_REACHED)
        assertThat(decide(reminder = checkpoint, settings = settings, progress = 39.0).fire).isTrue()
    }

    @Test
    fun `checks run in a fixed order`() {
        val everything = ReminderSettings(isEnabled = false, stopAtGoal = true, weekDays = setOf(DayOfWeek.MONDAY))
        assertThat(decide(now = "2026-10-21T12:00", settings = everything).reason).isEqualTo(Reason.TOO_LATE)
        assertThat(decide(settings = everything).reason).isEqualTo(Reason.DISABLED)
        val goalAndSnooze = ReminderSettings(stopAtGoal = true, snoozeAfterLogMinutes = 30)
        val reason = decide(settings = goalAndSnooze, progress = 100.0, lastLog = instantAt("2026-10-21T09:59")).reason
        assertThat(reason).isEqualTo(Reason.GOAL_REACHED)
    }
}
