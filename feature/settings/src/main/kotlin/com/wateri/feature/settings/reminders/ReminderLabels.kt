package com.wateri.feature.settings.reminders

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.wateri.core.common.locale.LocaleWeek
import com.wateri.core.designsystem.R as DsR
import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.model.reminder.ReminderType
import com.wateri.core.model.reminder.WeekDayPreset
import com.wateri.feature.settings.R
import com.wateri.feature.settings.appearance.AppearanceLabels
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/** Labels for reminder values. */
internal object ReminderLabels {
    @StringRes
    fun type(type: ReminderType): Int = when (type) {
        ReminderType.STATIC -> R.string.settings_type_static
        ReminderType.INTERVAL -> R.string.settings_type_interval
        ReminderType.WATER_LEVEL -> R.string.settings_type_water_level
    }

    @StringRes
    fun typeDescription(type: ReminderType): Int = when (type) {
        ReminderType.STATIC -> R.string.settings_type_static_desc
        ReminderType.INTERVAL -> R.string.settings_type_interval_desc
        ReminderType.WATER_LEVEL -> R.string.settings_type_water_level_desc
    }

    @StringRes
    fun alarmClockMode(mode: AlarmClockMode): Int = when (mode) {
        AlarmClockMode.AUTO -> R.string.settings_alarm_clock_auto
        AlarmClockMode.ALWAYS -> R.string.settings_alarm_clock_always
        AlarmClockMode.NEVER -> R.string.settings_alarm_clock_never
    }

    @StringRes
    fun alarmClockModeDescription(mode: AlarmClockMode): Int = when (mode) {
        AlarmClockMode.AUTO -> R.string.settings_alarm_clock_auto_desc
        AlarmClockMode.ALWAYS -> R.string.settings_alarm_clock_always_desc
        AlarmClockMode.NEVER -> R.string.settings_alarm_clock_never_desc
    }

    /** Monday-first order for the week-days screen, rotated to start on [weekStart]. */
    fun orderedDays(weekStart: DayOfWeek): List<DayOfWeek> = List(7) { weekStart.plus(it.toLong()) }

    /** "Every day", "Weekdays", "Weekends" (each by the locale's weekend), "Never" or "Mon, Wed, Fri". */
    @Composable
    fun weekDaysSummary(days: Set<DayOfWeek>, weekStart: DayOfWeek): String {
        val locale = LocalConfiguration.current.locales[0]
        val preset = WeekDayPreset.of(days, LocaleWeek.weekend(locale))
        return when {
            preset != null -> stringResource(preset(preset))
            days.isEmpty() -> stringResource(R.string.settings_days_never)
            else -> shortDays(days, weekStart, locale, stringResource(DsR.string.ds_list_separator))
        }
    }

    @StringRes
    fun preset(preset: WeekDayPreset): Int = when (preset) {
        WeekDayPreset.EVERY_DAY -> R.string.settings_days_every
        WeekDayPreset.WEEKDAYS -> R.string.settings_days_weekdays
        WeekDayPreset.WEEKENDS -> R.string.settings_days_weekends
    }

    /** [days] in week order from [weekStart], by their short names in [locale]. */
    fun shortDays(days: Set<DayOfWeek>, weekStart: DayOfWeek, locale: Locale, separator: String): String =
        orderedDays(weekStart).filter {
            it in days
        }.joinToString(separator) { it.getDisplayName(TextStyle.SHORT, locale) }

    fun dayName(day: DayOfWeek): String = AppearanceLabels.dayName(day)
}
