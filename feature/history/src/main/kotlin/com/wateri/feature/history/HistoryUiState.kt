package com.wateri.feature.history

import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import java.time.LocalDate
import java.time.LocalTime

/** Everything the History tab draws. Built by [HistoryMapper]; formatting (locale, units) happens in the UI. */
data class HistoryUiState(
    val isLoading: Boolean = true,
    val period: HistoryPeriod = HistoryPeriod.DAY,
    val from: LocalDate = LocalDate.MIN,
    val to: LocalDate = LocalDate.MIN,
    val today: LocalDate = LocalDate.MIN,
    val unit: VolumeUnit = VolumeUnit.ML,
    /** The current daily goal (the goal line of the W/M/Y charts and the base of per-entry percent). */
    val goal: Milliliters = Milliliters.ZERO,
    /** Selected drink type id, or null for "All drinks". */
    val filter: Long? = null,
    val filterOptions: List<FilterOption> = emptyList(),
    val chart: HistoryChart = HistoryChart(),
    val stats: PeriodStats = PeriodStats(),
    val slices: List<DrinkSlice> = emptyList(),
    /** Day tab only: that day's entries, newest first. */
    val logs: List<LogItem> = emptyList(),
) {
    /** The shown period contains today, so there is nothing to step forward to. */
    val isCurrentPeriod: Boolean get() = !today.isBefore(from) && !today.isAfter(to)
    val selectedFilter: FilterOption? get() = filterOptions.firstOrNull { it.typeId == filter }
}

/** One entry of the drink filter. */
data class FilterOption(val typeId: Long, val name: String, val icon: String, val colorHex: String)

/**
 * Bars of the period chart. Day: 24 hourly bars ([ChartPoint.hour] = clock hour) plus [runningTotal]
 * (cumulative intake at the end of each hour, up to now). Week/Month: one bar per day. Year: one bar per month
 * holding that month's daily average. [goal] is the goal line (the daily goal; on Day the whole-day goal).
 */
data class HistoryChart(
    val points: List<ChartPoint> = emptyList(),
    val goal: Milliliters = Milliliters.ZERO,
    val runningTotal: List<Milliliters> = emptyList(),
) {
    val max: Milliliters get() = (points.map { it.value } + runningTotal + goal).maxOrNull() ?: Milliliters.ZERO
    val isEmpty: Boolean get() = points.none { it.value.value > 0.0 }
}

/** One bar. [date] is the day (W/M) or the month's first day (Y); [hour] the clock hour on the Day chart. */
data class ChartPoint(
    val index: Int,
    val value: Milliliters,
    val date: LocalDate? = null,
    val hour: Int? = null,
    val isFuture: Boolean = false,
    val isGoalReached: Boolean = false,
)

/**
 * Figures for the shown period. [total] and [average] follow the drink filter; [goalDays] and [bestStreak]
 * always count all drinks, because the goal is about all drinks. [average] is over [elapsedDays].
 */
data class PeriodStats(
    val total: Milliliters = Milliliters.ZERO,
    val average: Milliliters = Milliliters.ZERO,
    val dayGoal: Milliliters = Milliliters.ZERO,
    val goalDays: Int = 0,
    val elapsedDays: Int = 0,
    val bestStreak: Int = 0,
) {
    /** Day tab: share of that day's goal (unclamped). */
    val percent: Double get() = if (dayGoal.value > 0.0) total / dayGoal else 0.0
}

/** A donut slice: one drink type's hydrated volume, or the folded "Other" tail when [typeId] is null. */
data class DrinkSlice(
    val typeId: Long?,
    val name: String,
    val colorHex: String,
    val amount: Milliliters,
    val fraction: Float,
)

/** A row of "Today's logs" / All logs. [percentOfGoal] = hydrated ÷ that day's goal. */
data class LogItem(
    val id: Long,
    val name: String,
    val icon: String,
    val colorHex: String,
    val volume: Milliliters,
    val time: LocalTime,
    val percentOfGoal: Double,
    /** What counted toward the goal (volume × factor); differs from [volume] when the factor is not 1. */
    val hydrated: Milliliters = volume,
)
