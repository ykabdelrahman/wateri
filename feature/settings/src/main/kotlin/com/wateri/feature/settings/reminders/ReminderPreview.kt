package com.wateri.feature.settings.reminders

import com.wateri.core.domain.reminder.ReminderPlanner
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderType
import com.wateri.core.model.unit.Milliliters
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Previews of the INTERVAL and WATER_LEVEL plans, computed with the same [ReminderPlanner] the alarms use. */
internal object ReminderPreview {
    /** Checkpoints of a WATER_LEVEL day with the share of [goal] due by each. */
    fun waterLevel(
        settings: ReminderSettings,
        goal: Milliliters,
        day: LocalDate,
        zone: ZoneId,
        dayStartAt: LocalTime,
    ): List<WaterLevelPoint> {
        val plan = ReminderPlanner.planDay(
            previewable(settings, ReminderType.WATER_LEVEL),
            emptyList(),
            day,
            zone,
            dayStartAt,
        )
        return plan.mapNotNull { planned ->
            val percent = planned.checkpointPercent ?: return@mapNotNull null
            WaterLevelPoint(planned.at.atZone(zone).toLocalTime(), percent, goal * (percent / 100.0))
        }
    }

    /** How many reminders an INTERVAL day holds. */
    fun intervalCount(settings: ReminderSettings, day: LocalDate, zone: ZoneId, dayStartAt: LocalTime): Int =
        ReminderPlanner.planDay(previewable(settings, ReminderType.INTERVAL), emptyList(), day, zone, dayStartAt).size

    /** The plan as it would be on an included weekday with reminders on. */
    private fun previewable(settings: ReminderSettings, type: ReminderType) =
        settings.copy(isEnabled = true, type = type, weekDays = DayOfWeek.entries.toSet())
}
