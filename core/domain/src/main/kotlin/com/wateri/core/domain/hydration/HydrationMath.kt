package com.wateri.core.domain.hydration

import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters

/** Pure hydration arithmetic. Percent is unclamped (0..∞); the UI clamps for display. */
object HydrationMath {
    fun hydrated(volume: Milliliters, factor: HydrationFactor): Milliliters = volume * factor.value

    fun percent(consumed: Milliliters, goal: Milliliters): Double =
        if (goal.value <= 0.0) 0.0 else consumed / goal * 100.0

    fun remaining(consumed: Milliliters, goal: Milliliters): Milliliters = (goal - consumed).coerceAtLeastZero()

    /** Sum of [DrinkLog.hydrated] over non-archived entries. */
    fun total(logs: List<DrinkLog>): Milliliters =
        logs.asSequence().filterNot { it.isArchived }.fold(Milliliters.ZERO) { sum, log -> sum + log.hydrated }
}
