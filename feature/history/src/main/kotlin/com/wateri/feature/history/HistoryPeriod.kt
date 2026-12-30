package com.wateri.feature.history

import com.wateri.core.domain.usecase.HistoryRange
import java.time.DayOfWeek
import java.time.LocalDate

/** The D / W / M / Y tabs. Each maps an anchor day to the range it shows and steps by its own length. */
enum class HistoryPeriod {
    DAY,
    WEEK,
    MONTH,
    YEAR,
    ;

    fun rangeOf(anchor: LocalDate, weekStart: DayOfWeek): HistoryRange = when (this) {
        DAY -> HistoryRange.day(anchor)
        WEEK -> HistoryRange.week(anchor, weekStart)
        MONTH -> HistoryRange.month(anchor)
        YEAR -> HistoryRange.year(anchor)
    }

    /** [anchor] moved by [steps] periods (negative = back in time). */
    fun shift(anchor: LocalDate, steps: Long): LocalDate = when (this) {
        DAY -> anchor.plusDays(steps)
        WEEK -> anchor.plusWeeks(steps)
        MONTH -> anchor.plusMonths(steps)
        YEAR -> anchor.plusYears(steps)
    }
}
