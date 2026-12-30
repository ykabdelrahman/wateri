package com.wateri.core.domain.achievement

import com.wateri.core.domain.hydration.DayGoal
import com.wateri.core.domain.hydration.HydrationMath
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** One app day's hydrated total and the goal that applied that day. */
internal data class DayResult(val total: Milliliters, val goal: Milliliters) {
    fun reached(ratio: Double = 1.0): Boolean = goal.value > 0.0 && total >= goal * ratio
}

/** Per app day (respecting `dayStartAt`), non-archived logs only. */
internal object DailyTotals {
    fun of(
        logs: List<DrinkLog>,
        dayStartAt: LocalTime,
        zone: ZoneId,
        fallbackGoal: Milliliters,
    ): Map<LocalDate, DayResult> = logs
        .filterNot { it.isArchived }
        .groupBy { DayWindow.dayOf(it.loggedAt, dayStartAt, zone) }
        .mapValues { (_, dayLogs) -> DayResult(HydrationMath.total(dayLogs), DayGoal.of(dayLogs, fallbackGoal)) }
}
