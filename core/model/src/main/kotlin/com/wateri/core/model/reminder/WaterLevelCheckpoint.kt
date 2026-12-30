package com.wateri.core.model.reminder

import java.time.LocalTime

/** A WATER_LEVEL reminder: at [time] the user should be at [percent] % of the goal. */
data class WaterLevelCheckpoint(val percent: Int, val time: LocalTime) {
    init {
        require(percent in 1..100) { "Checkpoint percent must be 1..100, was $percent" }
    }

    companion object {
        val DEFAULT_PERCENTS = listOf(15, 30, 40, 50, 60, 75, 90, 100)
    }
}
