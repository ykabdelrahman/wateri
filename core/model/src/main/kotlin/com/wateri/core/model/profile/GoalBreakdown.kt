package com.wateri.core.model.profile

import com.wateri.core.model.unit.Milliliters
import kotlin.math.roundToLong

/**
 * How the suggested daily goal is put together, line by line, for the "How your goal is calculated" sheet.
 *
 * The parts are unrounded estimates in millilitres. [roundingMl] is whatever the formula's own rounding adds
 * (it rounds to 10 ml), so `baseline + weight + activity + sex + pregnancy + climate + rounding == total` exactly.
 * - [baselineMl]: the part every adult gets, whatever they enter.
 * - [weightMl]: added for body weight.
 * - [activityMl]: added for the activity level on top of "sedentary" (0 when sedentary).
 * - [sexMl]: the formula's energy term is a little higher for men; 0 for everyone else.
 * - [pregnancyMl]: +300 ml pregnant, +700 ml breastfeeding, else 0.
 * - [climateMl]: +500 ml hot, +200 ml cold, 0 temperate.
 */
data class GoalBreakdown(
    val baselineMl: Double,
    val weightMl: Double,
    val activityMl: Double,
    val sexMl: Double,
    val pregnancyMl: Double,
    val climateMl: Double,
    val roundingMl: Double,
    val total: Milliliters,
) {
    /** Sum of the parts before rounding. */
    val partsMl: Double get() = baselineMl + weightMl + activityMl + sexMl + pregnancyMl + climateMl

    /**
     * The lines as shown, each rounded to [stepMl], plus a rounding line that makes the shown lines add up to
     * [total] exactly (0 when they already do).
     */
    fun displayLines(stepMl: Double = DISPLAY_STEP_ML): DisplayLines {
        fun r(v: Double) = (v / stepMl).roundToLong() * stepMl
        val baseline = r(baselineMl)
        val weight = r(weightMl)
        val activity = r(activityMl)
        val sex = r(sexMl)
        val pregnancy = r(pregnancyMl)
        val climate = r(climateMl)
        val rounding = total.value - (baseline + weight + activity + sex + pregnancy + climate)
        return DisplayLines(baseline, weight, activity, sex, pregnancy, climate, rounding, total.value)
    }

    /** Millilitre values as the sheet prints them; they add up to [totalMl]. */
    data class DisplayLines(
        val baselineMl: Double,
        val weightMl: Double,
        val activityMl: Double,
        val sexMl: Double,
        val pregnancyMl: Double,
        val climateMl: Double,
        val roundingMl: Double,
        val totalMl: Double,
    )

    companion object {
        const val DISPLAY_STEP_ML = 10.0
    }
}
