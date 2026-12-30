package com.wateri.core.domain.hydration

import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters

/** One day's hydration state. [logs] are the day's non-archived entries, oldest first. */
data class DailyProgress(
    val total: Milliliters,
    val goal: Milliliters,
    val percent: Double,
    val remaining: Milliliters,
    val logs: List<DrinkLog>,
) {
    val isGoalReached: Boolean get() = goal.value > 0.0 && total >= goal

    companion object {
        fun of(logs: List<DrinkLog>, goal: Milliliters): DailyProgress {
            val active = logs.filterNot { it.isArchived }.sortedBy { it.loggedAt }
            val total = HydrationMath.total(active)
            return DailyProgress(
                total = total,
                goal = goal,
                percent = HydrationMath.percent(total, goal),
                remaining = HydrationMath.remaining(total, goal),
                logs = active,
            )
        }
    }
}
