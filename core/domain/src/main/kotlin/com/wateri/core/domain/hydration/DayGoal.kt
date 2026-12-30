package com.wateri.core.domain.hydration

import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters

/** The goal that applied on a past day, from the goals recorded on its logs. */
object DayGoal {
    /** `goalAtLog` of the day's latest non-archived log that recorded one; [fallback] (current goal) otherwise. */
    fun of(dayLogs: List<DrinkLog>, fallback: Milliliters): Milliliters = dayLogs
        .filter { !it.isArchived && it.goalAtLog != null }
        .maxWithOrNull(compareBy<DrinkLog> { it.loggedAt }.thenBy { it.id })
        ?.goalAtLog
        ?: fallback
}
