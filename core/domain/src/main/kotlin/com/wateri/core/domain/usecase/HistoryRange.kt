package com.wateri.core.domain.usecase

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** An inclusive range of app days for the History tabs (Day / Week / Month / Year). */
data class HistoryRange(val from: LocalDate, val to: LocalDate) {
    init {
        require(!to.isBefore(from)) { "to ($to) must not be before from ($from)" }
    }

    val days: List<LocalDate> get() = generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }.toList()

    companion object {
        fun day(day: LocalDate) = HistoryRange(day, day)

        fun week(containing: LocalDate, weekStart: DayOfWeek): HistoryRange {
            val start = containing.with(TemporalAdjusters.previousOrSame(weekStart))
            return HistoryRange(start, start.plusDays(6))
        }

        fun month(containing: LocalDate) =
            HistoryRange(containing.withDayOfMonth(1), containing.with(TemporalAdjusters.lastDayOfMonth()))

        fun year(containing: LocalDate) =
            HistoryRange(containing.withDayOfYear(1), containing.with(TemporalAdjusters.lastDayOfYear()))
    }
}
