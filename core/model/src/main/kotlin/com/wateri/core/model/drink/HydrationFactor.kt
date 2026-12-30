package com.wateri.core.model.drink

import kotlin.math.abs

/**
 * Multiplier from raw drink volume to the amount that counts toward the goal (water = 1.0, coffee = 0.9).
 *
 * Policy (December 2026): no drink counts for more than its volume, so every factor offered for NEW drinks, cups
 * and logs is at most [MAX] (1.0) and custom drinks pick from [CUSTOM_RANGE]. [RANGE] stays wider only so that
 * history logged before the policy (a milk at 1.2) still loads unchanged: stored logs are never rewritten.
 */
@JvmInline
value class HydrationFactor(val value: Double) {
    init {
        require(value in RANGE) { "Hydration factor must be in $RANGE, was $value" }
    }

    /** This factor, or [MAX] when it is higher. */
    fun capped(): HydrationFactor = if (value > MAX) WATER else this

    /** True when a drink counts for something other than its volume. */
    val differsFromVolume: Boolean get() = abs(value - 1.0) > EPSILON

    companion object {
        /** Every factor that may be stored (old history included). */
        val RANGE = 0.0..2.0

        /** The highest factor for new drinks, cups and logs. */
        const val MAX = 1.0

        /** What the custom-drink slider offers. */
        val CUSTOM_RANGE = 0.5..MAX

        val WATER = HydrationFactor(1.0)

        private const val EPSILON = 1e-6
    }
}
