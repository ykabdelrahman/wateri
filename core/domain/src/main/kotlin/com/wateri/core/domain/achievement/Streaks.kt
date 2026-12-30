package com.wateri.core.domain.achievement

import java.time.LocalDate

/** Consecutive-day runs over a set of qualifying days. */
internal object Streaks {
    /** Longest run of consecutive calendar days in [days]. */
    fun longest(days: Set<LocalDate>): Int {
        var best = 0
        var run = 0
        var previous: LocalDate? = null
        for (day in days.sorted()) {
            run = if (previous != null && previous.plusDays(1) == day) run + 1 else 1
            best = maxOf(best, run)
            previous = day
        }
        return best
    }

    /**
     * The run that is still alive: ends today, or yesterday (today can still qualify). 0 otherwise.
     * Mirrors the original's partial-progress rule.
     */
    fun current(days: Set<LocalDate>, today: LocalDate): Int {
        var cursor = if (today in days) today else today.minusDays(1)
        var run = 0
        while (cursor in days) {
            run++
            cursor = cursor.minusDays(1)
        }
        return run
    }
}
