package com.wateri.feature.history

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Locale-aware formatting shared by the History and All logs screens. */
internal class HistoryFormats(val locale: Locale, private val is24Hour: Boolean, val unit: VolumeUnit) {
    private fun pattern(skeleton: String): DateTimeFormatter =
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)

    private val hourOnly = pattern(if (is24Hour) "H" else "ha")
    private val clock = pattern(if (is24Hour) "Hm" else "hma")
    val weekday: DateTimeFormatter = pattern("EEE")
    val weekdayDay: DateTimeFormatter = pattern("EEEd")
    val dayMonth: DateTimeFormatter = pattern("MMMd")
    val dayOnly: DateTimeFormatter = pattern("d")
    val longDay: DateTimeFormatter = pattern("EEEEMMMMd")
    val fullDay: DateTimeFormatter = pattern("EEEEMMMMdy")
    val month: DateTimeFormatter = pattern("MMM")
    val narrowMonth: DateTimeFormatter = pattern("MMMMM")
    val monthYear: DateTimeFormatter = pattern("MMMMy")
    val year: DateTimeFormatter = pattern("y")

    fun volume(value: Milliliters): String = VolumeFormatter.format(value, unit, locale)

    fun number(value: Milliliters): String = VolumeFormatter.formatNumber(value, unit, locale)

    fun hour(hour: Int): String = LocalTime.of(hour, 0).format(hourOnly).replace(" ", " ")

    fun time(value: LocalTime): String = value.format(clock)
}

@Composable
internal fun rememberHistoryFormats(unit: VolumeUnit): HistoryFormats {
    val locale = LocalConfiguration.current.locales[0]
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    return remember(locale, is24Hour, unit) { HistoryFormats(locale, is24Hour, unit) }
}

/** "Today", "Yesterday", "Mon, Oct 19"; "Oct 18 – 24"; "October 2026"; "2026". */
@Composable
internal fun periodLabel(state: HistoryUiState, formats: HistoryFormats): String = when (state.period) {
    HistoryPeriod.DAY -> dayLabel(state.from, state.today, formats)

    HistoryPeriod.WEEK -> {
        val end = if (state.from.month == state.to.month) formats.dayOnly else formats.dayMonth
        "${state.from.format(formats.dayMonth)} – ${state.to.format(end)}"
    }

    HistoryPeriod.MONTH -> state.from.format(formats.monthYear)

    HistoryPeriod.YEAR -> state.from.format(formats.year)
}

@Composable
internal fun dayLabel(day: LocalDate, today: LocalDate, formats: HistoryFormats): String = when (day) {
    today -> stringResource(R.string.history_today)
    today.minusDays(1) -> stringResource(R.string.history_yesterday)
    else -> day.format(formats.longDay)
}
