package com.wateri.core.domain.reminder

import com.wateri.core.model.reminder.ReminderSettings
import java.time.Duration
import java.time.Instant

/**
 * Fire-time filter, reproducing the original's `mj8.d` (analysis §1): an alarm only becomes a notification when
 * every condition still holds at the moment it is delivered. Checks run in the order of [Reason].
 */
object ReminderGate {
    /** Alarms delivered this late (or later) are dropped, e.g. after the device was off. */
    val MAX_LATENESS: Duration = Duration.ofMinutes(60)

    /**
     * The allowance for reminders armed inexactly (no exact-alarm grant): Android may batch those and hold them
     * back for about an hour, so the exact-alarm cut-off would drop reminders that are merely late.
     */
    val MAX_INEXACT_LATENESS: Duration = Duration.ofMinutes(120)

    /** The lateness cut-off for a reminder armed exactly or, when [armedInexact], inexactly. */
    fun maxLateness(armedInexact: Boolean): Duration = if (armedInexact) MAX_INEXACT_LATENESS else MAX_LATENESS

    enum class Reason {
        FIRE,
        TOO_LATE,
        DISABLED,
        WEEKDAY_EXCLUDED,
        GOAL_REACHED,
        SNOOZED_AFTER_LOG,
        CHECKPOINT_REACHED,
    }

    data class Decision(val fire: Boolean, val reason: Reason)

    /**
     * [progressPercent] is today's unclamped fill percentage (0..∞); [lastLoggedAt] the newest active log;
     * [maxLateness] the TOO_LATE cut-off (see [maxLateness]).
     */
    fun shouldFire(
        now: Instant,
        planned: PlannedReminder,
        settings: ReminderSettings,
        progressPercent: Double,
        lastLoggedAt: Instant?,
        maxLateness: Duration = MAX_LATENESS,
    ): Decision {
        val reason = when {
            Duration.between(planned.at, now) >= maxLateness -> Reason.TOO_LATE
            !settings.isEnabled -> Reason.DISABLED
            planned.day.dayOfWeek !in settings.weekDays -> Reason.WEEKDAY_EXCLUDED
            settings.stopAtGoal && progressPercent >= FULL_PERCENT -> Reason.GOAL_REACHED
            isSnoozed(now, settings.snoozeAfterLogMinutes, lastLoggedAt) -> Reason.SNOOZED_AFTER_LOG
            isCheckpointReached(planned.checkpointPercent, progressPercent) -> Reason.CHECKPOINT_REACHED
            else -> Reason.FIRE
        }
        return Decision(fire = reason == Reason.FIRE, reason = reason)
    }

    private fun isSnoozed(now: Instant, snoozeMinutes: Int?, lastLoggedAt: Instant?): Boolean {
        if (snoozeMinutes == null || lastLoggedAt == null) return false
        return Duration.between(lastLoggedAt, now) < Duration.ofMinutes(snoozeMinutes.toLong())
    }

    /** WATER_LEVEL only: skip a checkpoint the user already reached. */
    private fun isCheckpointReached(checkpointPercent: Int?, progressPercent: Double): Boolean =
        checkpointPercent != null && progressPercent >= checkpointPercent

    private const val FULL_PERCENT = 100.0
}
