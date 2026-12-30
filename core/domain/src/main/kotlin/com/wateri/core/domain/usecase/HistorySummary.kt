package com.wateri.core.domain.usecase

import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.LocalDate

/** One day in a history range. [percent] is unclamped. */
data class DaySummary(
    val date: LocalDate,
    val total: Milliliters,
    val goal: Milliliters,
    val percent: Double,
    val logs: List<DrinkLog>,
) {
    val isGoalReached: Boolean get() = goal.value > 0.0 && total >= goal
}

/**
 * History for a [HistoryRange]: every day (empty days included), the range total, the average over days that
 * are not in the future, the number of goal days and hydrated volume per drink type (for the donut).
 */
data class HistorySummary(
    val range: HistoryRange,
    val days: List<DaySummary>,
    val total: Milliliters,
    val dailyAverage: Milliliters,
    val goalDays: Int,
    val byDrinkType: Map<Long, Milliliters>,
) {
    val logs: List<DrinkLog> get() = days.flatMap { it.logs }
}
