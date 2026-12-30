package com.wateri.core.model.reminder

import java.time.DayOfWeek

/**
 * The week-day shortcuts. The weekend is the locale's (`WeekendDays`), and a preset is stored as the explicit day
 * set it produced, so changing language never rewrites a saved filter; [of] names a stored set only while it
 * still equals what the preset gives today.
 */
enum class WeekDayPreset {
    EVERY_DAY,
    WEEKDAYS,
    WEEKENDS,
    ;

    fun days(weekend: Set<DayOfWeek>): Set<DayOfWeek> = when (this) {
        EVERY_DAY -> ALL_DAYS
        WEEKDAYS -> ALL_DAYS - weekend
        WEEKENDS -> weekend
    }

    companion object {
        private val ALL_DAYS = DayOfWeek.entries.toSet()

        fun of(days: Set<DayOfWeek>, weekend: Set<DayOfWeek>): WeekDayPreset? =
            entries.firstOrNull { it.days(weekend) == days }
    }
}
